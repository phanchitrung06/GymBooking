package test.gymbooking.Service;

import org.springframework.stereotype.Service;
import test.gymbooking.Dao.Daoschedule;
import test.gymbooking.objects.schedule;
import test.gymbooking.payload.SlotResponse;
import java.util.List;
@Service
public class scheduleServices {
    private final Daoschedule dao;

    public scheduleServices(Daoschedule dao) {
        this.dao = dao;
    }
    public List<schedule> getAll()
    {
        return dao.getAll();
    }
    public schedule getbyId(int id)
    {
        return dao.getbyId(id);
    }
    public schedule them(schedule user)
    {
        return dao.them(user);
    }
    public schedule capnhat(int id,schedule user)
    {
        return dao.capnhat(id,user);
    }
    public void xoa(int id)
    {
        dao.xoa(id);
    }
    public List<schedule> getbyTrainerId(int trainerId)
    {
        return dao.getbyTrainerId(trainerId);
    }
     public List<schedule> getAvailableSlots(int trainerId)
    {
        return dao.getAvailableSlots(trainerId);
    }
       public List<schedule> getBookedSlots(int trainerId)
    {
        return dao.getBookedSlots(trainerId);
    }
    public schedule updateSlotStatus(int scheduleId,String status)
        {
            schedule sch=dao.getbyId(scheduleId);
            if(sch != null) {
                sch.setStatus(status);
                return dao.capnhat(scheduleId,sch);
            }
            return null;
        }
    public SlotResponse createSlot(int trainerId, schedule request)
    {
        // Check for time conflicts
        if(dao.hasTimeConflict(trainerId, request.getStartTime(), request.getEndTime())) {
            throw new RuntimeException("Time slot conflicts with existing schedule");
        }

        schedule newSchedule = new schedule(
        trainerId,
        request.getStartTime(),
        request.getEndTime(),
        "available"  // Default status
            );
         schedule savedSchedule = dao.them(newSchedule);
        return new SlotResponse(
        savedSchedule.getId(),
        savedSchedule.getTrainerId(),
        savedSchedule.getStartTime(),
        savedSchedule.getEndTime(),
        savedSchedule.getStatus()
    );
    }

    public boolean checkConflict(int trainerId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime) {
        return dao.hasTimeConflict(trainerId, startTime, endTime);
    }
}
