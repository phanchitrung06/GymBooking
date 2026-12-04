package test.gymbooking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import test.gymbooking.objects.schedule;

import java.time.LocalDateTime;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<schedule, Integer> {
    List<schedule> findByTrainerId(int trainerId);

    List<schedule> findByTrainerIdAndStatus(int trainerId, String status);

    @Query("""
            select case when count(s) > 0 then true else false end
            from schedule s
            where s.trainerId = :trainerId
              and s.startTime < :endTime
              and s.endTime > :startTime
            """)
    boolean hasTimeConflict(
            @Param("trainerId") int trainerId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}
