package com.karthick.logistics.shipment.controller;

import com.karthick.logistics.shipment.dto.*;
import com.karthick.logistics.shipment.entity.Shipment;
import com.karthick.logistics.shipment.entity.ShipmentStatus;
import com.karthick.logistics.shipment.service.ShipmentService;
import com.karthick.logistics.shipment.service.ShipmentStatusHistoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shipments")
@RequiredArgsConstructor
public class ShipmentController {

    private static final long LOCAL_TEST_CUSTOMER_ID = 1L;

    private final ShipmentService shipmentService;

    private final ShipmentStatusHistoryService shipmentStatusHistoryService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookShipmentResponse bookShipment(
            @Valid @RequestBody BookShipmentRequest request
            ){

        Shipment shipment = shipmentService.bookShipment(request, LOCAL_TEST_CUSTOMER_ID);

        return  new BookShipmentResponse(
                shipment.getTrackingNumber(),
                shipment.getStatus()
        );
    }

    @GetMapping("/{trackingNumber}")
    public ShipmentDetailsResponse getBookShipment(
            @PathVariable("trackingNumber") String trackingNumber){

        return  shipmentService.getShipmentDetails(trackingNumber);
    }

    @PutMapping("/{shipmentId}/status")
    public ResponseEntity<Void> updateShipmentStatus(
            @PathVariable Long shipmentId,
            @RequestBody UpdateShipmentStatusRequest request
            ){

        shipmentService.updateShipmentStatus(
                shipmentId,
                request.status(),
                1L
        );

        return ResponseEntity.noContent().build();

    }

    @GetMapping("/{trackingNumber}/history")
    public ResponseEntity<ShipmentStatusHistoryResponse> getShipmentTrackingHistory(
            @PathVariable String trackingNumber
    ){
        ShipmentStatusHistoryResponse response =
                shipmentStatusHistoryService
                        .getShipmentTrackingHistory(trackingNumber);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{shipmentId}/assign")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignShipmentToAgent(
            @PathVariable Long shipmentId,
            @Valid @RequestBody AssignShipmentRequest request
    ){

        shipmentService.assignShipmentToAgent(
                shipmentId,
                request.agentId(),
                1L
        );
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<CustomerShipmentResponse>> getCustomerShipments(
            @PathVariable Long customerId
    ){

        List<CustomerShipmentResponse> response =
                shipmentService.getCustomerShipments(customerId);

        return  ResponseEntity.ok(response);
    }
}
