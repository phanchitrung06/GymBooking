package test.gymbooking.Service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import test.gymbooking.dto.BookingDto;
import test.gymbooking.objects.booking;
import test.gymbooking.objects.schedule;
import test.gymbooking.repository.BookingRepository;
import test.gymbooking.repository.UserRepository;

import java.time.LocalDateTime;

@Service
public class bookingServices {
    private final BookingRepository repository;
    private final scheduleServices scheduleService;
    private final UserRepository userRepository;

    public bookingServices(BookingRepository repository, scheduleServices scheduleService, UserRepository userRepository) {
        this.repository = repository;
        this.scheduleService = scheduleService;
        this.userRepository = userRepository;
    }

    public Page<BookingDto> getAll(Pageable pageable) {
        return repository.findAll(pageable).map(BookingDto::from);
    }

    public BookingDto getbyId(int id) {
        return BookingDto.from(repository.findById(id).orElse(null));
    }

    public Page<BookingDto> getByUserId(int userId, Pageable pageable) {
        return repository.findByUserId(userId, pageable).map(BookingDto::from);
    }

    public Page<BookingDto> getByScheduleId(int scheduleId, Pageable pageable) {
        return repository.findByScheduleId(scheduleId, pageable).map(BookingDto::from);
    }

    @Transactional
    public BookingDto createBooking(int userId, int scheduleId) {
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found");
        }

      schedule sch = scheduleService.getScheduleEntityByIdForUpdate(scheduleId);
        if (sch == null) {
            throw new IllegalArgumentException("Schedule not found");
        }
        if (!"available".equals(sch.getStatus())) {
            throw new IllegalStateException("Schedule is not available for booking");
        }
        if (sch.getStartTime() == null) {
            throw new IllegalStateException("Schedule start time is missing");
        }
        if (!sch.getStartTime().isAfter(LocalDateTime.now())) {
            throw new IllegalStateException("Schedule has already started");
        }

        booking newBooking = new booking(
                null,
                userId,
                scheduleId,
                "confirmed",
                new java.sql.Date(System.currentTimeMillis())
        );

        booking savedBooking = repository.save(newBooking);
        scheduleService.updateSlotStatus(scheduleId, "booked");

        return BookingDto.from(savedBooking);
    }

    @Transactional
    public void cancelBooking(int bookingId) {
        booking bk = repository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if (!"confirmed".equals(bk.getStatus())) {
            throw new IllegalStateException("Only confirmed bookings can be cancelled");
        }

       schedule sch = scheduleService.getScheduleEntityByIdForUpdate(bk.getScheduleId());
        if (sch == null) {
            throw new IllegalStateException("Booking schedule not found");
        }

        bk.setStatus("cancelled");
        repository.save(bk);

        if (!repository.existsByScheduleIdAndStatus(bk.getScheduleId(), "confirmed")) {
            scheduleService.updateSlotStatus(bk.getScheduleId(), "available");
        }
    }
}
