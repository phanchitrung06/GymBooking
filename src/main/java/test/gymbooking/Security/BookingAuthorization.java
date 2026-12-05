package test.gymbooking.Security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import test.gymbooking.repository.BookingRepository;
import test.gymbooking.repository.UserRepository;

@Component("bookingAuthorization")
public class BookingAuthorization {
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ScheduleAuthorization scheduleAuthorization;

    public BookingAuthorization(
            BookingRepository bookingRepository,
            UserRepository userRepository,
            ScheduleAuthorization scheduleAuthorization) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.scheduleAuthorization = scheduleAuthorization;
    }

    public boolean isCurrentUser(int userId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return userRepository.findByEmail(authentication.getName())
                .map(user -> user.getId() == userId)
                .orElse(false);
    }

    public boolean canViewBooking(int bookingId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return bookingRepository.findById(bookingId)
                .map(booking -> {
                    if (hasRole(authentication, "USER")
                            && isCurrentUser(booking.getUserId(), authentication)) {
                        return true;
                    }
                    return hasRole(authentication, "TRAINER")
                            && scheduleAuthorization.ownsSchedule(booking.getScheduleId(), authentication);
                })
                .orElse(false);
    }

    private boolean hasRole(Authentication authentication, String role) {
        String authority = "ROLE_" + role;
        return authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> authority.equals(grantedAuthority.getAuthority()));
    }
}
