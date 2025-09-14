package com.assignment.reservations.controller;

import com.assignment.reservations.model.dto.ReservationDto;
import com.assignment.reservations.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Controller
@RequestMapping("/api/reservations")
@Tag(name = "Reservations", description = "Manage Reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @Operation(summary = "Create a reservation", description = "Creates a new reservation and updates availability for slot")
    public ResponseEntity<ReservationDto> createReservation(@RequestBody ReservationDto reservationDto) {
        return ResponseEntity.created(URI.create("/api/reservations"))
                .body(reservationService.createReservation(reservationDto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retrieve a reservation", description = "Retrieves a reservation")
    public ResponseEntity<ReservationDto> getReservation(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.getReservationById(id));
    }

    @DeleteMapping("/cancel/{id}")
    @Operation(summary = "Delete a reservation", description = "Deletes a reservation and updates availability for slot")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        reservationService.deleteReservationById(id);
        return ResponseEntity.noContent().build();
    }
}
