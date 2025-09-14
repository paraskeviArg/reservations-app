package com.assignment.reservations.controller;

import com.assignment.reservations.model.dto.SlotDto;
import com.assignment.reservations.service.SlotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/api/slots")
@Tag(name = "Slots", description = "Manage slots")
public class SlotController {

    private final SlotService slotService;

    public SlotController(SlotService slotService) {
        this.slotService = slotService;
    }

    @GetMapping("/available")
    @Operation(summary = "Retrieve all available slots", description = "Retrieves all available slots with option for pagination")
    public ResponseEntity<List<SlotDto>> getAvailableSlots(
            @RequestParam Integer limit) {
        List<SlotDto> slots = slotService.getAvailableSlots(limit);
        return ResponseEntity.ok(slots);
    }
}
