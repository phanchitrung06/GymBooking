package test.gymbooking.Service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import test.gymbooking.dto.BookingDto;
import test.gymbooking.objects.booking;
import test.gymbooking.objects.schedule;
import test.gymbooking.repository.BookingRepository;

@Service
public class bookingServices {
    private final BookingRepository repository;
    private final scheduleServices scheduleService;

    public bookingServices(BookingRepository repository, scheduleServices scheduleService) {
        this.repository = repository;
        this.scheduleService = scheduleService;
    }

    public Page<BookingDto> getAll(Pageable pageable) {
        return repository.findAll(pageable).map(BookingDto::from);
    }

    public BookingDto getbyId(int id) {
        return BookingDto.from(repository.findById(id).orElse(null));
    }

    public BookingDto them(booking user) {
        user.setId(null);
        return BookingDto.from(repository.save(user));
    }

    public BookingDto capnhat(int id, booking user) {
        user.setId(id);
        return BookingDto.from(repository.existsById(id) ? repository.save(user) : user);
    }

    public void xoa(int id) {
        repository.deleteById(id);
    }

    public Page<BookingDto> getByUserId(int userId, Pageable pageable) {
        return repository.findByUserId(userId, pageable).map(BookingDto::from);
    }

    public Page<BookingDto> getByScheduleId(int scheduleId, Pageable pageable) {
        return repository.findByScheduleId(scheduleId, pageable).map(BookingDto::from);
    }

    @Transactional
    public BookingDto createBooking(int userId, int scheduleId) {
        // Check if schedule exists and is available
        schedule sch = scheduleService.getScheduleEntityById(scheduleId);
        if (sch == null) {
            throw new RuntimeException("Schedule not found");
        }
        if (!"available".equals(sch.getStatus())) {
            throw new RuntimeException("Schedule is not available for booking");
        }

        // Create booking
        booking newBooking = new booking(
                null,
                userId,
                scheduleId,
                "confirmed",
                new java.sql.Date(System.currentTimeMillis())
        );

        booking savedBooking = repository.save(newBooking);

        // Update schedule status to booked
        scheduleService.updateSlotStatus(scheduleId, "booked");

        return BookingDto.from(savedBooking);
    }

    @Transactional
    public void cancelBooking(int bookingId) {
        booking bk = repository.findById(bookingId).orElse(null);
        if (bk == null) {
            throw new RuntimeException("Booking not found");
        }

        // Update booking status to cancelled
        bk.setStatus("cancelled");
        repository.save(bk);

        // Update schedule status back to available
        scheduleService.updateSlotStatus(bk.getScheduleId(), "available");
    }
}
