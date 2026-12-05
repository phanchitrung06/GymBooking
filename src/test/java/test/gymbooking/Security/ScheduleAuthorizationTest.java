package test.gymbooking.Security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import test.gymbooking.objects.schedule;
import test.gymbooking.objects.trainer;
import test.gymbooking.objects.users;
import test.gymbooking.repository.ScheduleRepository;
import test.gymbooking.repository.TrainerRepository;
import test.gymbooking.repository.UserRepository;

import java.util.Optional;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScheduleAuthorizationTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private ScheduleRepository scheduleRepository;

    @InjectMocks
    private ScheduleAuthorization authorization;

    @Test
    void onlyAllowsCreatingSlotsForTheAuthenticatedTrainersProfile() {
        var authentication = new UsernamePasswordAuthenticationToken("trainer@example.com", "token", List.of());
        users user = new users(7, "Trainer", "trainer@example.com", "encoded", null, "TRAINER");
        trainer trainerProfile = new trainer(12, 7, "5 years", 300000f);
        when(userRepository.findByEmail("trainer@example.com")).thenReturn(Optional.of(user));
        when(trainerRepository.findByUserId(7)).thenReturn(Optional.of(trainerProfile));

        assertThat(authorization.isCurrentTrainer(12, authentication)).isTrue();
        assertThat(authorization.isCurrentTrainer(13, authentication)).isFalse();
    }

    @Test
    void checksScheduleOwnershipThroughItsTrainerProfile() {
        var authentication = new UsernamePasswordAuthenticationToken("trainer@example.com", "token", List.of());
        users user = new users(7, "Trainer", "trainer@example.com", "encoded", null, "TRAINER");
        trainer trainerProfile = new trainer(12, 7, "5 years", 300000f);
        when(scheduleRepository.findById(33))
                .thenReturn(Optional.of(new schedule(33, 12, null, null, "available")));
        when(userRepository.findByEmail("trainer@example.com")).thenReturn(Optional.of(user));
        when(trainerRepository.findByUserId(7)).thenReturn(Optional.of(trainerProfile));

        assertThat(authorization.ownsSchedule(33, authentication)).isTrue();
    }
}
