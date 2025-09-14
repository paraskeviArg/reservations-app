package com.assignment.reservations.service;

import com.assignment.reservations.common.error.exceptions.ResourceNotFoundException;
import com.assignment.reservations.model.dto.ReservationDto;
import com.assignment.reservations.model.entity.ReservationEntity;
import com.assignment.reservations.repository.ReservationRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import static com.assignment.reservations.mapping.ReservationMapper.toReservationDto;
import static com.assignment.reservations.mapping.ReservationMapper.toReservationEntity;

@Service
@Slf4j
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final SlotService slotService;

    public ReservationService(ReservationRepository reservationRepository, SlotService slotService) {
        this.reservationRepository = reservationRepository;
        this.slotService = slotService;
    }

    @Transactional
    public ReservationDto createReservation(ReservationDto reservationDto) {
        slotService.updateSlotAvailability(reservationDto.slotId(), true);
        try {
            ReservationEntity reservationEntity = reservationRepository.save(toReservationEntity(reservationDto));
            return toReservationDto(reservationEntity);
        } catch (DataIntegrityViolationException dataViolationEx) {
            throw dataViolationEx;
        } catch (Exception ex) {
            throw new RuntimeException("Reservation creation failed");
        }
    }

    public ReservationDto getReservationById(Long id) {
        try {
            ReservationEntity entity = reservationRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Reservation with id " + id + " not found"));
            return toReservationDto(entity);
        } catch (ResourceNotFoundException notFoundEx) {
            throw notFoundEx;
        } catch (Exception ex) {
            throw new RuntimeException("Reservation with id " + id + " could not be retrieved");
        }

    }

    @Transactional
    public void deleteReservationById(Long id) {
        Long slotId = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found"))
                .getSlotId();

        slotService.updateSlotAvailability(slotId, false);
        try {
            reservationRepository.deleteById(id);
        } catch (Exception e) {
            throw new RuntimeException("Reservation deletion for id " + id + " failed");
        }
    }
}
