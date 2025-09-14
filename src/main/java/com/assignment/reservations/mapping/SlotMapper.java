package com.assignment.reservations.mapping;

import com.assignment.reservations.model.dto.SlotDto;
import com.assignment.reservations.model.entity.SlotEntity;

public class SlotMapper {

    public static SlotDto toSlotDto(SlotEntity slotEntity) {
        if (slotEntity == null) return null;

        return new SlotDto(slotEntity.getId(), slotEntity.startTime, slotEntity.endTime, slotEntity.isReserved);
    }

    public static SlotEntity toSlotEntity(SlotDto slotDto) {
        if (slotDto == null) return null;

        SlotEntity slotEntity = new SlotEntity();
        slotEntity.setId(slotDto.id());
        slotEntity.setStartTime(slotDto.startTime());
        slotEntity.setEndTime(slotDto.endTime());
        slotEntity.isReserved = slotDto.isReserved();

        return slotEntity;
    }
}
