package test.gymbooking.Controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import test.gymbooking.Service.scheduleServices;
import test.gymbooking.Service.usersServices;
import test.gymbooking.objects.schedule;
import test.gymbooking.objects.users;
import test.gymbooking.payload.SlotResponse;

import java.util.List;
@RestController
@RequestMapping("/schedule")
public class scheduleController {
    private final scheduleServices se;
    public scheduleController(scheduleServices se)
    {
        this.se=se;
    }
    @GetMapping("/read")
    public List<schedule>getAll()
    {
        return se.getAll();
    }
    @GetMapping("/read/{id}")
    public schedule getbyId( @PathVariable int id)
    {
        return se.getbyId(id);
    }
    @PostMapping("/create")
    public schedule them(@Valid @RequestBody schedule s)
    {
        return se.them(s);
    }
    @PutMapping("/update/{id}")
    public schedule capnhat( @PathVariable int id, @Valid @RequestBody schedule s)
    {
        return se.capnhat(id,s);
    }
    @DeleteMapping("/delete/{id}")
    public void xoa(@PathVariable int id)
    {
        se.xoa(id);
    }
    @PostMapping("/create/{userId}")
    public SlotResponse createSlot(@PathVariable int userId, @Valid @RequestBody schedule slot)
    {
            return se.createSlot(userId, slot);
    }
    @GetMapping("/trainer/{trainerId}")
    public List<schedule> getbyTrainerId(@PathVariable int trainerId)
    {
        return se.getbyTrainerId(trainerId);
    }
     @GetMapping("/trainer/{trainerId}/available")
    public List<schedule> getAvailableSlots(@PathVariable int trainerId)
    {
        return se.getAvailableSlots(trainerId);
    }
       @GetMapping("/trainer/{trainerId}/booked")
     public List<schedule> getBookedSlots(@PathVariable int trainerId)
    {
     return se.getBookedSlots(trainerId);
    }
     @PutMapping ("/updateStatus/{scheduleId}")
    public schedule updateSlotStatus(@PathVariable int scheduleId, @RequestParam String status)
 {
    return se.updateSlotStatus(scheduleId,status);
    }

    @GetMapping("/check-conflict/{trainerId}")
    public boolean checkConflict(
            @PathVariable int trainerId,
            @RequestParam String startTime,
            @RequestParam String endTime) {
        try {
            java.time.LocalDateTime start = java.time.LocalDateTime.parse(startTime);
            java.time.LocalDateTime end = java.time.LocalDateTime.parse(endTime);
            return se.checkConflict(trainerId, start, end);
        } catch (Exception e) {
            throw new RuntimeException("Invalid date format. Use: yyyy-MM-ddTHH:mm:ss");
        }
    }
    }

