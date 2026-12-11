package com.karthick.logistics.shipment.dto;

import com.karthick.logistics.shipment.entity.ShipmentStatus;

import java.time.LocalDateTime;

public record ShipmentStatusHistoryItemResponse(
        ShipmentStatus status,
        Long changedBy,
        LocalDateTime changedAt
) {
}
