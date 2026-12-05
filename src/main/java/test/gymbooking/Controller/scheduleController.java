package test.gymbooking.Controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import test.gymbooking.Service.scheduleServices;
import test.gymbooking.dto.ScheduleDto;
import test.gymbooking.objects.schedule;
import test.gymbooking.Common.BaseController;
import test.gymbooking.Common.ApiResponse;
import test.gymbooking.Common.PageResponse;
@RestController
@RequestMapping("/schedule")
public class scheduleController extends BaseController {
    private final scheduleServices se;
    public scheduleController(scheduleServices se)
    {
        this.se=se;
    }
    @GetMapping("/read")
    public ApiResponse<PageResponse<ScheduleDto>> getAll(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable)
    {
        return createSuccessResponse(PageResponse.from(se.getAll(pageable)));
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
    public ApiResponse<PageResponse<ScheduleDto>> getbyTrainerId(
            @PathVariable int trainerId,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable)
    {
        return createSuccessResponse(PageResponse.from(se.getbyTrainerId(trainerId, pageable)));
    }
     @GetMapping("/trainer/{trainerId}/available")
    public ApiResponse<PageResponse<ScheduleDto>> getAvailableSlots(
            @PathVariable int trainerId,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable)
    {
        return createSuccessResponse(PageResponse.from(se.getAvailableSlots(trainerId, pageable)));
    }
       @GetMapping("/trainer/{trainerId}/booked")
     public ApiResponse<PageResponse<ScheduleDto>> getBookedSlots(
             @PathVariable int trainerId,
             @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable)
    {
     return createSuccessResponse(PageResponse.from(se.getBookedSlots(trainerId, pageable)));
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

