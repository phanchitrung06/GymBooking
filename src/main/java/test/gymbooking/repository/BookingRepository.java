package test.gymbooking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import test.gymbooking.objects.booking;

public interface BookingRepository extends JpaRepository<booking, Integer> {
    Page<booking> findByUserId(int userId, Pageable pageable);

    Page<booking> findByScheduleId(int scheduleId, Pageable pageable);

    boolean existsByScheduleIdAndStatus(int scheduleId, String status);
}
