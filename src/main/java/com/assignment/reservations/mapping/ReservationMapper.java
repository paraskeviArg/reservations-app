package com.assignment.reservations.mapping;

import com.assignment.reservations.model.dto.ReservationDto;
import com.assignment.reservations.model.entity.ReservationEntity;

public class ReservationMapper {

    public static ReservationDto toReservationDto(ReservationEntity reservationEntity) {
        if (reservationEntity == null) return null;

        return new ReservationDto(reservationEntity.getId(), reservationEntity.getUserId(), reservationEntity.getSlotId());
    }

    public static ReservationEntity toReservationEntity(ReservationDto reservationDto) {
        if (reservationDto == null) return null;

        ReservationEntity reservationEntity = new ReservationEntity();
        reservationEntity.setId(reservationDto.id());
        reservationEntity.setUserId(reservationDto.userId());
        reservationEntity.setSlotId(reservationDto.slotId());

        return reservationEntity;
    }
}
