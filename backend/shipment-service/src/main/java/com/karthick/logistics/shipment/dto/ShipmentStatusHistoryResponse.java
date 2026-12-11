package com.karthick.logistics.shipment.dto;

import com.karthick.logistics.shipment.entity.ShipmentStatus;

import java.util.List;

public record ShipmentStatusHistoryResponse(
        String trackingNumber,
        ShipmentStatus currentStatus,
        List<ShipmentStatusHistoryItemResponse> history
) {
}
