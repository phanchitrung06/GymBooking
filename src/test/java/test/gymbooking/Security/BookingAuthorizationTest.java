package test.gymbooking.Security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import test.gymbooking.objects.booking;
import test.gymbooking.objects.users;
import test.gymbooking.repository.BookingRepository;
import test.gymbooking.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingAuthorizationTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ScheduleAuthorization scheduleAuthorization;

    @InjectMocks
    private BookingAuthorization authorization;

    @Test
    void memberCanViewOnlyTheirOwnBooking() {
        var authentication = new UsernamePasswordAuthenticationToken(
                "member@example.com",
                "token",
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
        users member = new users(7, "Member", "member@example.com", "encoded", null, "USER");
        when(userRepository.findByEmail("member@example.com")).thenReturn(Optional.of(member));
        when(bookingRepository.findById(15))
                .thenReturn(Optional.of(new booking(15, 7, 22, "confirmed", null)));
        when(bookingRepository.findById(16))
                .thenReturn(Optional.of(new booking(16, 8, 24, "confirmed", null)));

        assertThat(authorization.canViewBooking(15, authentication)).isTrue();
        assertThat(authorization.canViewBooking(16, authentication)).isFalse();
    }

    @Test
    void trainerCanViewBookingsForTheirOwnSchedule() {
        var authentication = new UsernamePasswordAuthenticationToken(
                "trainer@example.com",
                "token",
                List.of(new SimpleGrantedAuthority("ROLE_TRAINER"))
        );
        when(bookingRepository.findById(15))
                .thenReturn(Optional.of(new booking(15, 7, 22, "confirmed", null)));
        when(scheduleAuthorization.ownsSchedule(22, authentication)).thenReturn(true);

        assertThat(authorization.canViewBooking(15, authentication)).isTrue();
    }
}
