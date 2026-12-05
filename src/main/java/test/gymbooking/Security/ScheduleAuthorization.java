package test.gymbooking.Security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import test.gymbooking.repository.ScheduleRepository;
import test.gymbooking.repository.TrainerRepository;
import test.gymbooking.repository.UserRepository;

import java.util.Objects;

@Component("scheduleAuthorization")
public class ScheduleAuthorization {
    private final UserRepository userRepository;
    private final TrainerRepository trainerRepository;
    private final ScheduleRepository scheduleRepository;

    public ScheduleAuthorization(
            UserRepository userRepository,
            TrainerRepository trainerRepository,
            ScheduleRepository scheduleRepository) {
        this.userRepository = userRepository;
        this.trainerRepository = trainerRepository;
        this.scheduleRepository = scheduleRepository;
    }

    public boolean isCurrentTrainer(int trainerId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return userRepository.findByEmail(authentication.getName())
                .flatMap(user -> trainerRepository.findByUserId(user.getId()))
                .map(trainer -> Objects.equals(trainer.getId(), trainerId))
                .orElse(false);
    }

    public boolean ownsSchedule(int scheduleId, Authentication authentication) {
        return scheduleRepository.findById(scheduleId)
                .map(schedule -> isCurrentTrainer(schedule.getTrainerId(), authentication))
                .orElse(false);
    }
}
