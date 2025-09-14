package com.assignment.reservations.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public record SlotDto(
        @Schema(description = "Slot ID", example = "1")
        Long id,

        @Schema(description = "Start time of slot", example = "2024-12-29T14:00:00")
        LocalDateTime startTime,

        @Schema(description = "End time of slot", example = "2024-12-29T14:00:00")
        LocalDateTime endTime,

        @Schema(description = "Availability of slot", example = "true")
        boolean isReserved) {
}
