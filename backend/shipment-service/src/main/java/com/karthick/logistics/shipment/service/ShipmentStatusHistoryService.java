package com.karthick.logistics.shipment.service;

import com.karthick.logistics.shipment.dto.ShipmentStatusHistoryItemResponse;
import com.karthick.logistics.shipment.dto.ShipmentStatusHistoryResponse;
import com.karthick.logistics.shipment.entity.Shipment;
import com.karthick.logistics.shipment.entity.ShipmentStatus;
import com.karthick.logistics.shipment.entity.ShipmentStatusHistory;
import com.karthick.logistics.shipment.exception.ShipmentNotFoundException;
import com.karthick.logistics.shipment.repository.ShipmentRepository;
import com.karthick.logistics.shipment.repository.ShipmentStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShipmentStatusHistoryService {

    private final ShipmentStatusHistoryRepository shipmentStatusHistoryRepository;
    private final ShipmentRepository shipmentRepository;

    public List<ShipmentStatusHistory> getShipmentHistory(Long shipmentId){
        return shipmentStatusHistoryRepository
                .findByShipmentIdOrderByChangedAtDesc(shipmentId);
    }

    public void saveStatusHistory(
            Shipment shipment,
            ShipmentStatus status,
            Long changedBy
    ){
        ShipmentStatusHistory history = new ShipmentStatusHistory();

       history.setShipment(shipment);
       history.setStatus(status);
       history.setChangedBy(changedBy);

       shipmentStatusHistoryRepository.save(history);
    }

    public ShipmentStatusHistoryResponse getShipmentTrackingHistory(
            String trackingNumber){

        Shipment shipment = shipmentRepository
                .findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ShipmentNotFoundException(
                        "Shipment not Found"
                ));

        List<ShipmentStatusHistory> history =
                shipmentStatusHistoryRepository
                        .findByShipmentIdOrderByChangedAtDesc(shipment.getId());

        List<ShipmentStatusHistoryItemResponse> historyResponses =
                new ArrayList<>();

        for (ShipmentStatusHistory item : history) {

            ShipmentStatusHistoryItemResponse response =
                    new ShipmentStatusHistoryItemResponse(
                            item.getStatus(),
                            item.getChangedBy(),
                            item.getChangedAt()
                    );

            historyResponses.add(response);
        }

        return new ShipmentStatusHistoryResponse(
                shipment.getTrackingNumber(),
                shipment.getStatus(),
                historyResponses
        );


    }
}
