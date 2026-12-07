package test.gymbooking.Service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import test.gymbooking.objects.booking;
import test.gymbooking.objects.schedule;
import test.gymbooking.repository.BookingRepository;
import test.gymbooking.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServicesTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private scheduleServices scheduleService;

    @Mock
    private UserRepository userRepository;

    private bookingServices service;

    @BeforeEach
    void setUp() {
        service = new bookingServices(bookingRepository, scheduleService, userRepository);
    }

    @Test
    void createBookingRequiresAnExistingUser() {
        when(userRepository.existsById(7)).thenReturn(false);

        assertThatThrownBy(() -> service.createBooking(7, 12))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User not found");

        verify(scheduleService, never()).getScheduleEntityByIdForUpdate(12);
    }

    @Test
    void createBookingRequiresAnExistingSchedule() {
        when(userRepository.existsById(7)).thenReturn(true);
        when(scheduleService.getScheduleEntityByIdForUpdate(12)).thenReturn(null);

        assertThatThrownBy(() -> service.createBooking(7, 12))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Schedule not found");

        verify(bookingRepository, never()).save(org.mockito.ArgumentMatchers.any(booking.class));
    }

    @Test
    void createBookingRejectsUnavailableSchedules() {
        when(userRepository.existsById(7)).thenReturn(true);
        when(scheduleService.getScheduleEntityByIdForUpdate(12))
                .thenReturn(new schedule(12, 3, LocalDateTime.now().plusHours(1),
                        LocalDateTime.now().plusHours(2), "booked"));

        assertThatThrownBy(() -> service.createBooking(7, 12))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Schedule is not available for booking");

        verify(bookingRepository, never()).save(org.mockito.ArgumentMatchers.any(booking.class));
    }

    @Test
    void createBookingRejectsSchedulesThatHaveAlreadyStarted() {
        when(userRepository.existsById(7)).thenReturn(true);
        when(scheduleService.getScheduleEntityByIdForUpdate(12))
                .thenReturn(new schedule(12, 3, LocalDateTime.now().minusMinutes(1),
                        LocalDateTime.now().plusMinutes(59), "available"));

        assertThatThrownBy(() -> service.createBooking(7, 12))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Schedule has already started");

        verify(bookingRepository, never()).save(org.mockito.ArgumentMatchers.any(booking.class));
    }

    @Test
    void createBookingConfirmsTheBookingAndMarksTheScheduleBooked() {
        when(userRepository.existsById(7)).thenReturn(true);
        when(scheduleService.getScheduleEntityByIdForUpdate(12))
                .thenReturn(new schedule(12, 3, LocalDateTime.now().plusHours(1),
                        LocalDateTime.now().plusHours(2), "available"));
        booking savedBooking = new booking(5, 7, 12, "confirmed", null);
        when(bookingRepository.save(org.mockito.ArgumentMatchers.any(booking.class))).thenReturn(savedBooking);

        var result = service.createBooking(7, 12);

        assertThat(result.status()).isEqualTo("confirmed");
        assertThat(result.userId()).isEqualTo(7);
        assertThat(result.scheduleId()).isEqualTo(12);
        verify(scheduleService).updateSlotStatus(12, "booked");
    }

    @Test
    void cancelBookingOnlyCancelsConfirmedBookingsAndReleasesTheirSchedule() {
        booking confirmedBooking = new booking(5, 7, 12, "confirmed", null);
        schedule existingSchedule = new schedule(12, 3, LocalDateTime.now().plusHours(1),
                LocalDateTime.now().plusHours(2), "booked");
        when(bookingRepository.findById(5)).thenReturn(Optional.of(confirmedBooking));
        when(scheduleService.getScheduleEntityByIdForUpdate(12)).thenReturn(existingSchedule);
        when(bookingRepository.existsByScheduleIdAndStatus(12, "confirmed")).thenReturn(false);

        service.cancelBooking(5);

        assertThat(confirmedBooking.getStatus()).isEqualTo("cancelled");
        verify(scheduleService).updateSlotStatus(12, "available");
    }

    @Test
    void cancelBookingRejectsAlreadyCancelledBookings() {
        booking cancelledBooking = new booking(5, 7, 12, "cancelled", null);
        when(bookingRepository.findById(5)).thenReturn(Optional.of(cancelledBooking));

        assertThatThrownBy(() -> service.cancelBooking(5))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Only confirmed bookings can be cancelled");

        verify(scheduleService, never()).updateSlotStatus(12, "available");
    }

    @Test
    void cancelBookingKeepsScheduleBookedWhenAnotherConfirmedBookingExists() {
        booking confirmedBooking = new booking(5, 7, 12, "confirmed", null);
        when(bookingRepository.findById(5)).thenReturn(Optional.of(confirmedBooking));
        when(scheduleService.getScheduleEntityByIdForUpdate(12))
                .thenReturn(new schedule(12, 3, LocalDateTime.now().plusHours(1),
                        LocalDateTime.now().plusHours(2), "booked"));
        when(bookingRepository.existsByScheduleIdAndStatus(12, "confirmed")).thenReturn(true);

        service.cancelBooking(5);

        assertThat(confirmedBooking.getStatus()).isEqualTo("cancelled");
        verify(scheduleService, never()).updateSlotStatus(12, "available");
    }
}
