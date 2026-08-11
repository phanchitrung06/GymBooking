package test.gymbooking.Service;

import org.springframework.stereotype.Service;
import test.gymbooking.Dao.Daobooking;
import test.gymbooking.objects.booking;
import test.gymbooking.objects.schedule;

import java.util.Date;
import java.util.List;

@Service
public class bookingServices {
    private final Daobooking dao;
    private final scheduleServices scheduleService;

    public bookingServices(Daobooking dao, scheduleServices scheduleService) {
        this.dao = dao;
        this.scheduleService = scheduleService;
    }

    public List<booking> getAll() {
        return dao.getAll();
    }

    public booking getbyId(int id) {
        return dao.getbyId(id);
    }

    public booking them(booking user) {
        return dao.them(user);
    }

    public booking capnhat(int id, booking user) {
        return dao.capnhat(id, user);
    }

    public void xoa(int id) {
        dao.xoa(id);
    }

    public List<booking> getByUserId(int userId) {
        return dao.getByUserId(userId);
    }

    public List<booking> getByScheduleId(int scheduleId) {
        return dao.getByScheduleId(scheduleId);
    }

    public booking createBooking(int userId, int scheduleId) {
        // Check if schedule exists and is available
        schedule sch = scheduleService.getbyId(scheduleId);
        if (sch == null) {
            throw new RuntimeException("Schedule not found");
        }
        if (!"available".equals(sch.getStatus())) {
            throw new RuntimeException("Schedule is not available for booking");
        }

        // Create booking
        booking newBooking = new booking(
                0, // id will be auto-generated
                userId,
                scheduleId,
                "confirmed",
                new java.sql.Date(System.currentTimeMillis())
        );

        booking savedBooking = dao.them(newBooking);

        // Update schedule status to booked
        scheduleService.updateSlotStatus(scheduleId, "booked");

        return savedBooking;
    }

    public void cancelBooking(int bookingId) {
        booking bk = dao.getbyId(bookingId);
        if (bk == null) {
            throw new RuntimeException("Booking not found");
        }

        // Update booking status to cancelled
        bk.setStatus("cancelled");
        dao.capnhat(bookingId, bk);

        // Update schedule status back to available
        scheduleService.updateSlotStatus(bk.getScheduleId(), "available");
    }
}
