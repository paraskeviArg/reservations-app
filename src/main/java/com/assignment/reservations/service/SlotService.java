package com.assignment.reservations.service;

import com.assignment.reservations.common.error.exceptions.ResourceNotFoundException;
import com.assignment.reservations.mapping.SlotMapper;
import com.assignment.reservations.model.dto.SlotDto;
import com.assignment.reservations.model.entity.SlotEntity;
import com.assignment.reservations.repository.SlotRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SlotService {

    private final SlotRepository slotRepository;

    public SlotService(SlotRepository slotRepository) {
        this.slotRepository = slotRepository;
    }

    public List<SlotDto> getAvailableSlots(Integer limit) {
        try {
            if (limit == null) {
                return slotRepository.findByIsReservedFalse()
                        .stream()
                        .map(SlotMapper::toSlotDto).toList();
            } else {
                return slotRepository.findAllByIsReservedFalseOrderByStartTimeDesc(PageRequest.of(0, limit))
                        .stream()
                        .map(SlotMapper::toSlotDto).toList();
            }
        } catch (Exception e) {
            throw new RuntimeException("Available slots could not be retrieved");
        }
    }

    public void updateSlotAvailability(Long id, boolean isReserved) {
        try {
            SlotEntity slot = slotRepository.findByIdForUpdate(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Slot not found"));

            slot.setReserved(isReserved);
            slotRepository.save(slot);
        } catch (ResourceNotFoundException notFoundEx) {
            throw notFoundEx;
        } catch (Exception e) {
            throw new RuntimeException("Slot could not be retrieved");
        }
    }
}
