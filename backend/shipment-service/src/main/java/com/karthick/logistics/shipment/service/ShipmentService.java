package com.karthick.logistics.shipment.service;

import com.karthick.logistics.shipment.dto.BookShipmentRequest;
import com.karthick.logistics.shipment.dto.BookShipmentResponse;
import com.karthick.logistics.shipment.dto.CustomerShipmentResponse;
import com.karthick.logistics.shipment.dto.ShipmentDetailsResponse;
import com.karthick.logistics.shipment.entity.Shipment;
import com.karthick.logistics.shipment.entity.ShipmentStatus;
import com.karthick.logistics.shipment.exception.InvalidShipmentStatusException;
import com.karthick.logistics.shipment.exception.ShipmentNotFoundException;
import com.karthick.logistics.shipment.repository.ShipmentRepository;
import com.karthick.logistics.shipment.repository.ShipmentStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.InvalidPropertiesFormatException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final ShipmentStatusHistoryRepository shipmentStatusHistoryRepository;
    private final ShipmentStatusHistoryService shipmentStatusHistoryService;

    @Transactional
    public Shipment bookShipment(BookShipmentRequest request,Long customerId){
        Shipment shipment = new Shipment();

        shipment.setCustomerId(customerId);
        shipment.setTrackingNumber("SLP-" + UUID.randomUUID());
        shipment.setStatus(ShipmentStatus.BOOKED);

        shipment.setSenderName(request.senderName());
        shipment.setSenderPhone(request.senderPhone());
        shipment.setPickupAddress(request.pickupAddress());
        shipment.setPickupCity(request.pickupCity());
        shipment.setPickupState(request.pickupState());
        shipment.setPickupPostalCode(request.pickupPostalCode());

        shipment.setRecipientName(request.recipientName());
        shipment.setRecipientPhone(request.recipientPhone());
        shipment.setDeliveryAddress(request.deliveryAddress());
        shipment.setDeliveryCity(request.deliveryCity());
        shipment.setDeliveryState(request.deliveryState());
        shipment.setDeliveryPostalCode(request.deliveryPostalCode());

        shipment.setParcelDescription(request.parcelDescription());
        shipment.setWeightKg(request.weightKg());

        Shipment savedShipment = shipmentRepository.save(shipment);

        shipmentStatusHistoryService.saveStatusHistory(
                savedShipment,
                ShipmentStatus.BOOKED,
                customerId
        );

        return savedShipment;
    }

    public ShipmentDetailsResponse getShipmentDetails(String trackingNumber){

        Shipment shipment = shipmentRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ShipmentNotFoundException(
                         "Shipment not found"
                ));

        return new ShipmentDetailsResponse(
                shipment.getTrackingNumber(),
                shipment.getStatus(),
                shipment.getSenderName(),
                shipment.getSenderPhone(),
                shipment.getPickupAddress(),
                shipment.getPickupCity(),
                shipment.getPickupState(),
                shipment.getPickupPostalCode(),
                shipment.getRecipientName(),
                shipment.getRecipientPhone(),
                shipment.getDeliveryAddress(),
                shipment.getDeliveryCity(),
                shipment.getDeliveryState(),
                shipment.getDeliveryPostalCode(),
                shipment.getParcelDescription(),
                shipment.getWeightKg(),
                shipment.getAssignedAgentId(),
                shipment.getCreatedAt()
        );
    }

 public boolean isValidStatusTransition(ShipmentStatus currentStatus,
                                        ShipmentStatus newStatus){

        switch (currentStatus){

            case BOOKED:
                return newStatus == ShipmentStatus.ASSIGNED;

            case ASSIGNED:
                return  newStatus == ShipmentStatus.PICKED_UP;

            case PICKED_UP:
                return  newStatus == ShipmentStatus.IN_TRANSIT;

            case IN_TRANSIT:
                return  newStatus == ShipmentStatus.OUT_FOR_DELIVERY;

            case OUT_FOR_DELIVERY:
                return  newStatus  == ShipmentStatus.DELIVERED;

            case DELIVERED:
                return false;

            default:
                return false;
        }
 }

 @Transactional
 public void updateShipmentStatus(
         Long shipmentId,
         ShipmentStatus newStatus,
         Long changedBy
 ){
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ShipmentNotFoundException(
                        "Shipment not found"
                ));

        if(!isValidStatusTransition(shipment.getStatus(), newStatus)){
            throw new InvalidShipmentStatusException(
                    "Invalid shipment status transition"
            );
        }

        shipment.setStatus(newStatus);
        shipmentRepository.save(shipment);

        shipmentStatusHistoryService.saveStatusHistory(
                shipment,
                newStatus,
                changedBy);

 }

 @Transactional
 public void assignShipmentToAgent(
         Long shimentId,
         Long agentId,
         Long assignedBy
 ){

        Shipment shipment = shipmentRepository.findById(shimentId)
                .orElseThrow(() -> new ShipmentNotFoundException(
                      "Shipment not Found"
                ));

        if(!isValidStatusTransition(
                shipment.getStatus(),
                ShipmentStatus.ASSIGNED
        )){
            throw new InvalidShipmentStatusException(
                    "Shipment cannot assigned in its current status"
            );
        }

        shipment.setAssignedAgentId(agentId);
        shipment.setStatus(ShipmentStatus.ASSIGNED);

        shipmentStatusHistoryService.saveStatusHistory(
                shipment,
                ShipmentStatus.ASSIGNED,
                assignedBy
        );
 }

 public List<CustomerShipmentResponse> getCustomerShipments(Long customerId){

        List<Shipment> shipments = shipmentRepository
                .findByCustomerIdOrderByCreatedAtDesc(customerId);

        return  shipments.stream()
                .map(shipment -> new CustomerShipmentResponse(
                        shipment.getTrackingNumber(),
                        shipment.getRecipientName(),
                        shipment.getDeliveryCity(),
                        shipment.getParcelDescription(),
                        shipment.getWeightKg(),
                        shipment.getStatus(),
                        shipment.getCreatedAt()
                )).toList();
 }

}
