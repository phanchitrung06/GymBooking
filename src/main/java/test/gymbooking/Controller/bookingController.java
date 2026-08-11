package test.gymbooking.Controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import test.gymbooking.Service.bookingServices;
import test.gymbooking.objects.booking;

import java.util.List;

@RestController
@RequestMapping("/booking")
public class bookingController {
    private final bookingServices se;

    public bookingController(bookingServices se) {
        this.se = se;
    }

    @GetMapping("/read")
    public List<booking> getAll() {
        return se.getAll();
    }

    @GetMapping("/read/{id}")
    public booking getbyId(@PathVariable int id) {
        return se.getbyId(id);
    }

    @PostMapping("/create")
    public booking them(@Valid @RequestBody booking s) {
        return se.them(s);
    }

    @PutMapping("/update/{id}")
    public booking capnhat(@PathVariable int id, @Valid @RequestBody booking s) {
        return se.capnhat(id, s);
    }

    @DeleteMapping("/delete/{id}")
    public void xoa(@PathVariable int id) {
        se.xoa(id);
    }

    @GetMapping("/user/{userId}")
    public List<booking> getByUserId(@PathVariable int userId) {
        return se.getByUserId(userId);
    }

    @GetMapping("/schedule/{scheduleId}")
    public List<booking> getByScheduleId(@PathVariable int scheduleId) {
        return se.getByScheduleId(scheduleId);
    }

    @PostMapping("/reserve/{userId}/{scheduleId}")
    public booking createBooking(@PathVariable int userId, @PathVariable int scheduleId) {
        return se.createBooking(userId, scheduleId);
    }

    @PutMapping("/cancel/{bookingId}")
    public void cancelBooking(@PathVariable int bookingId) {
        se.cancelBooking(bookingId);
    }
}
