package test.gymbooking.Service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import test.gymbooking.dto.ScheduleDto;
import test.gymbooking.objects.schedule;
import test.gymbooking.repository.ScheduleRepository;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class scheduleServices {
    private final ScheduleRepository repository;

    public scheduleServices(ScheduleRepository repository) {
        this.repository = repository;
    }
    public Page<ScheduleDto> getAll(Pageable pageable)
    {
        return repository.findAll(pageable).map(ScheduleDto::from);
    }
    public ScheduleDto getbyId(int id)
    {
        return ScheduleDto.from(getScheduleEntityById(id));
    }
    schedule getScheduleEntityById(int id)
    {
        return repository.findById(id).orElse(null);
    }
    public ScheduleDto capnhat(int id,schedule user)
    {
        schedule existingSchedule = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Schedule not found"));
        existingSchedule.setStartTime(user.getStartTime());
        existingSchedule.setEndTime(user.getEndTime());
        return ScheduleDto.from(repository.save(existingSchedule));
    }
    public void xoa(int id)
    {
        repository.deleteById(id);
    }
    public Page<ScheduleDto> getbyTrainerId(int trainerId, Pageable pageable)
    {
        return repository.findByTrainerId(trainerId, pageable).map(ScheduleDto::from);
    }
     public Page<ScheduleDto> getAvailableSlots(int trainerId, Pageable pageable)
    {
        return repository.findByTrainerIdAndStatus(trainerId, "available", pageable).map(ScheduleDto::from);
    }
       public Page<ScheduleDto> getBookedSlots(int trainerId, Pageable pageable)
    {
        return repository.findByTrainerIdAndStatus(trainerId, "booked", pageable).map(ScheduleDto::from);
    }
    public ScheduleDto updateSlotStatus(int scheduleId,String status)
        {
            schedule sch = getScheduleEntityById(scheduleId);
            if(sch != null) {
                sch.setStatus(status);
                return ScheduleDto.from(repository.save(sch));
            }
            return null;
        }
    @Transactional
        public ScheduleDto createSlot(int trainerId, LocalDateTime startTime, LocalDateTime endTime)
    {
        // Check for time conflicts
            if(repository.hasTimeConflict(trainerId, startTime, endTime)) {
            throw new RuntimeException("Time slot conflicts with existing schedule");
        }

        schedule newSchedule = new schedule(
        trainerId,
            startTime,
            endTime,
        "available"  // Default status
            );
         schedule savedSchedule = repository.save(newSchedule);
        return ScheduleDto.from(savedSchedule);
    }

    public boolean checkConflict(int trainerId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime) {
        return repository.hasTimeConflict(trainerId, startTime, endTime);
    }
    public schedule getScheduleEntityByIdForUpdate(int id) {
    return repository.findByIdForUpdate(id).orElse(null);
        }
}
