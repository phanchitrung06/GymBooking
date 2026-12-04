package test.gymbooking.dto;

import test.gymbooking.objects.booking;

import java.util.Date;

public record BookingDto(
        Integer id,
        int userId,
        int scheduleId,
        String status,
        Date createdAt) {

    public static BookingDto from(booking entity) {
        return entity == null ? null : new BookingDto(
                entity.getId(),
                entity.getUserId(),
                entity.getScheduleId(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }
}
