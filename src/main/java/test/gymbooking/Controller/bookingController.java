package test.gymbooking.Controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import test.gymbooking.Service.bookingServices;
import test.gymbooking.dto.BookingDto;
import test.gymbooking.objects.booking;
import test.gymbooking.Common.BaseController;
import test.gymbooking.Common.ApiResponse;
import test.gymbooking.Common.PageResponse;
@RestController
@RequestMapping("/booking")
public class bookingController extends BaseController {
    private final bookingServices se;

    public bookingController(bookingServices se) {
        this.se = se;
    }

    @GetMapping("/read")
    public ApiResponse<PageResponse<BookingDto>> getAll(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return createSuccessResponse(PageResponse.from(se.getAll(pageable)));
    }

    @GetMapping("/read/{id}")
    public ApiResponse<BookingDto> getbyId(@PathVariable int id) {
        return createSuccessResponse(se.getbyId(id));
    }

    @PostMapping("/create")
    public ApiResponse<BookingDto> them(@Valid @RequestBody booking s) {
        return createSuccessResponse(se.them(s));
    }

    @PutMapping("/update/{id}")
    public ApiResponse<BookingDto> capnhat(@PathVariable int id, @Valid @RequestBody booking s) {
        return createSuccessResponse(se.capnhat(id, s));
    }

    @DeleteMapping("/delete/{id}")
    public ApiResponse<Void> xoa(@PathVariable int id) {
        se.xoa(id);
        return createSuccessResponse(null);
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<PageResponse<BookingDto>> getByUserId(
            @PathVariable int userId,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return createSuccessResponse(PageResponse.from(se.getByUserId(userId, pageable)));
    }

    @GetMapping("/schedule/{scheduleId}")
    public ApiResponse<PageResponse<BookingDto>> getByScheduleId(
            @PathVariable int scheduleId,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return createSuccessResponse(PageResponse.from(se.getByScheduleId(scheduleId, pageable)));
    }

    @PostMapping("/reserve/{userId}/{scheduleId}")
    public ApiResponse<BookingDto> createBooking(@PathVariable int userId, @PathVariable int scheduleId) {
        return createSuccessResponse(se.createBooking(userId, scheduleId));
    }

    @PutMapping("/cancel/{bookingId}")
    public ApiResponse<Void> cancelBooking(@PathVariable int bookingId) {
        se.cancelBooking(bookingId);
        return createSuccessResponse(null);
    }
}
