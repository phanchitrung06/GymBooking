package test.gymbooking.Service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import test.gymbooking.dto.ScheduleDto;
import test.gymbooking.objects.schedule;
import test.gymbooking.repository.ScheduleRepository;
import java.util.List;
@Service
public class scheduleServices {
    private final ScheduleRepository repository;

    public scheduleServices(ScheduleRepository repository) {
        this.repository = repository;
    }
    public List<ScheduleDto> getAll()
    {
        return repository.findAll().stream().map(ScheduleDto::from).toList();
    }
    public ScheduleDto getbyId(int id)
    {
        return ScheduleDto.from(getScheduleEntityById(id));
    }
    schedule getScheduleEntityById(int id)
    {
        return repository.findById(id).orElse(null);
    }
    public ScheduleDto them(schedule user)
    {
        user.setId(null);
        return ScheduleDto.from(repository.save(user));
    }
    public ScheduleDto capnhat(int id,schedule user)
    {
        user.setId(id);
        return ScheduleDto.from(repository.existsById(id) ? repository.save(user) : user);
    }
    public void xoa(int id)
    {
        repository.deleteById(id);
    }
    public List<ScheduleDto> getbyTrainerId(int trainerId)
    {
        return repository.findByTrainerId(trainerId).stream().map(ScheduleDto::from).toList();
    }
     public List<ScheduleDto> getAvailableSlots(int trainerId)
    {
        return repository.findByTrainerIdAndStatus(trainerId, "available").stream().map(ScheduleDto::from).toList();
    }
       public List<ScheduleDto> getBookedSlots(int trainerId)
    {
        return repository.findByTrainerIdAndStatus(trainerId, "booked").stream().map(ScheduleDto::from).toList();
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
    public ScheduleDto createSlot(int trainerId, schedule request)
    {
        // Check for time conflicts
        if(repository.hasTimeConflict(trainerId, request.getStartTime(), request.getEndTime())) {
            throw new RuntimeException("Time slot conflicts with existing schedule");
        }

        schedule newSchedule = new schedule(
        trainerId,
        request.getStartTime(),
        request.getEndTime(),
        "available"  // Default status
            );
         schedule savedSchedule = repository.save(newSchedule);
        return ScheduleDto.from(savedSchedule);
    }

    public boolean checkConflict(int trainerId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime) {
        return repository.hasTimeConflict(trainerId, startTime, endTime);
    }
}
