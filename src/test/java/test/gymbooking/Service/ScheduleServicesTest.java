package test.gymbooking.Service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import test.gymbooking.objects.schedule;
import test.gymbooking.repository.ScheduleRepository;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScheduleServicesTest {

    @Mock
    private ScheduleRepository repository;

    @InjectMocks
    private scheduleServices service;

    @Test
    void updateKeepsScheduleOwnerAndStatusFromTheStoredRecord() {
        schedule existing = new schedule(8, 12, LocalDateTime.parse("2026-12-10T09:00:00"),
                LocalDateTime.parse("2026-12-10T10:00:00"), "available");
        schedule request = new schedule(8, 99, LocalDateTime.parse("2026-12-10T11:00:00"),
                LocalDateTime.parse("2026-12-10T12:00:00"), "booked");
        when(repository.findById(8)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        var result = service.capnhat(8, request);

        assertThat(result.trainerId()).isEqualTo(12);
        assertThat(result.status()).isEqualTo("available");
        assertThat(result.startTime()).isEqualTo(request.getStartTime());
        assertThat(result.endTime()).isEqualTo(request.getEndTime());
        verify(repository).save(existing);
    }

    @Test
    void createSlotUsesTrainerFromPathAndDefaultsStatusToAvailable() {
        LocalDateTime startTime = LocalDateTime.parse("2026-12-10T11:00:00");
        LocalDateTime endTime = LocalDateTime.parse("2026-12-10T12:00:00");
        when(repository.hasTimeConflict(12, startTime, endTime)).thenReturn(false);
        when(repository.save(any(schedule.class))).thenAnswer(invocation -> {
            schedule created = invocation.getArgument(0);
            created.setId(33);
            return created;
        });

        var result = service.createSlot(12, startTime, endTime);

        assertThat(result.trainerId()).isEqualTo(12);
        assertThat(result.startTime()).isEqualTo(startTime);
        assertThat(result.endTime()).isEqualTo(endTime);
        assertThat(result.status()).isEqualTo("available");
    }
}
