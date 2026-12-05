package test.gymbooking.Controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import test.gymbooking.Service.bookingServices;
import test.gymbooking.dto.BookingDto;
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
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PageResponse<BookingDto>> getAll(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return createSuccessResponse(PageResponse.from(se.getAll(pageable)));
    }

    @GetMapping("/read/{id}")
    @PreAuthorize("hasRole('ADMIN') or @bookingAuthorization.canViewBooking(#id, authentication)")
    public ApiResponse<BookingDto> getbyId(@PathVariable int id) {
        return createSuccessResponse(se.getbyId(id));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('USER') and @bookingAuthorization.isCurrentUser(#userId, authentication))")
    public ApiResponse<PageResponse<BookingDto>> getByUserId(
            @PathVariable int userId,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return createSuccessResponse(PageResponse.from(se.getByUserId(userId, pageable)));
    }

    @GetMapping("/schedule/{scheduleId}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('TRAINER') and @scheduleAuthorization.ownsSchedule(#scheduleId, authentication))")
    public ApiResponse<PageResponse<BookingDto>> getByScheduleId(
            @PathVariable int scheduleId,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return createSuccessResponse(PageResponse.from(se.getByScheduleId(scheduleId, pageable)));
    }

    @PostMapping("/reserve/{userId}/{scheduleId}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('USER') and @bookingAuthorization.isCurrentUser(#userId, authentication))")
    public ApiResponse<BookingDto> createBooking(@PathVariable int userId, @PathVariable int scheduleId) {
        return createSuccessResponse(se.createBooking(userId, scheduleId));
    }

    @PutMapping("/cancel/{bookingId}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('USER') and @bookingAuthorization.canViewBooking(#bookingId, authentication))")
    public ApiResponse<Void> cancelBooking(@PathVariable int bookingId) {
        se.cancelBooking(bookingId);
        return createSuccessResponse(null);
    }
}
