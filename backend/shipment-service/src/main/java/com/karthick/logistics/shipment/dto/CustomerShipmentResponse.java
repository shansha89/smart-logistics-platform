package com.karthick.logistics.shipment.dto;

import com.karthick.logistics.shipment.entity.ShipmentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CustomerShipmentResponse(
        String tackingNumber,
        String recipientName,
        String deliveryCity,
        String parcelDescription,
        BigDecimal weightKg,
        ShipmentStatus status,
        LocalDateTime createdAt
) {
}
