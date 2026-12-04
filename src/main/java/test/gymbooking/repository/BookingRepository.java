package test.gymbooking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import test.gymbooking.objects.booking;

import java.util.List;

public interface BookingRepository extends JpaRepository<booking, Integer> {
    List<booking> findByUserId(int userId);

    List<booking> findByScheduleId(int scheduleId);
}
