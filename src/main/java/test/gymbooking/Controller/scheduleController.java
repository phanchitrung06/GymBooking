package test.gymbooking.Controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import test.gymbooking.Service.scheduleServices;
import test.gymbooking.dto.ScheduleDto;
import test.gymbooking.objects.schedule;
import test.gymbooking.Common.BaseController;
import test.gymbooking.Common.ApiResponse;
import java.util.List;
@RestController
@RequestMapping("/schedule")
public class scheduleController extends BaseController {
    private final scheduleServices se;
    public scheduleController(scheduleServices se)
    {
        this.se=se;
    }
    @GetMapping("/read")
    public ApiResponse<List<ScheduleDto>> getAll()
    {
        return createSuccessResponse(se.getAll());
    }
    @GetMapping("/read/{id}")
    public ApiResponse<ScheduleDto> getbyId( @PathVariable int id)
    {
        return createSuccessResponse(se.getbyId(id));
    }
    @PostMapping("/create")
    public ApiResponse<ScheduleDto> them(@Valid @RequestBody schedule s)
    {
        return createSuccessResponse(se.them(s));
    }
    @PutMapping("/update/{id}")
    public ApiResponse<ScheduleDto> capnhat( @PathVariable int id, @Valid @RequestBody schedule s)
    {
        return createSuccessResponse(se.capnhat(id,s));
    }
    @DeleteMapping("/delete/{id}")
    public ApiResponse<Void> xoa(@PathVariable int id)
    {
        se.xoa(id);
        return createSuccessResponse(null);
    }
    @PostMapping("/create/{userId}")
    public ApiResponse<ScheduleDto> createSlot(@PathVariable int userId, @Valid @RequestBody schedule slot)
    {
            return createSuccessResponse(se.createSlot(userId, slot));
    }
    @GetMapping("/trainer/{trainerId}")
    public ApiResponse<List<ScheduleDto>> getbyTrainerId(@PathVariable int trainerId)
    {
        return createSuccessResponse(se.getbyTrainerId(trainerId));
    }
     @GetMapping("/trainer/{trainerId}/available")
    public ApiResponse<List<ScheduleDto>> getAvailableSlots(@PathVariable int trainerId)
    {
        return createSuccessResponse(se.getAvailableSlots(trainerId));
    }
       @GetMapping("/trainer/{trainerId}/booked")
     public ApiResponse<List<ScheduleDto>> getBookedSlots(@PathVariable int trainerId)
    {
     return createSuccessResponse(se.getBookedSlots(trainerId));
    }
     @PutMapping ("/updateStatus/{scheduleId}")
    public ApiResponse<ScheduleDto> updateSlotStatus(@PathVariable int scheduleId, @RequestParam String status)
 {
    return createSuccessResponse(se.updateSlotStatus(scheduleId,status));
    }

    @GetMapping("/check-conflict/{trainerId}")
    public ApiResponse<Boolean> checkConflict(
            @PathVariable int trainerId,
            @RequestParam String startTime,
            @RequestParam String endTime) {
        try {
            java.time.LocalDateTime start = java.time.LocalDateTime.parse(startTime);
            java.time.LocalDateTime end = java.time.LocalDateTime.parse(endTime);
            return createSuccessResponse(se.checkConflict(trainerId, start, end));
        } catch (Exception e) {
            throw new RuntimeException("Invalid date format. Use: yyyy-MM-ddTHH:mm:ss");
        }
    }
    }

