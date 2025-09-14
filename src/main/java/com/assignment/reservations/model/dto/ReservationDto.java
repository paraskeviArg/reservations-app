package com.assignment.reservations.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ReservationDto(
        @Schema(description = "Reservation ID", example = "1")
        Long id,

        @Schema(description = "User ID", example = "1")
        Long userId,

        @Schema(description = "Slot ID", example = "1")
        Long slotId) {
}
