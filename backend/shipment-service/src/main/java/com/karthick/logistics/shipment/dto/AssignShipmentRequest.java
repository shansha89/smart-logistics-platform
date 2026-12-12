package com.karthick.logistics.shipment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AssignShipmentRequest(
        @NotNull(message = "Agent ID is required")
        @Positive(message = "Agent ID must be postive")
        Long agentId
) {
}
