package test.gymbooking.dto;

import test.gymbooking.objects.schedule;

import java.time.LocalDateTime;

public record ScheduleDto(
        Integer id,
        int trainerId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String status) {

    public static ScheduleDto from(schedule entity) {
        return entity == null ? null : new ScheduleDto(
                entity.getId(),
                entity.getTrainerId(),
                entity.getStartTime(),
                entity.getEndTime(),
                entity.getStatus()
        );
    }
}
