package test.gymbooking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import test.gymbooking.objects.schedule;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.time.LocalDateTime;

public interface ScheduleRepository extends JpaRepository<schedule, Integer> {
    Page<schedule> findByTrainerId(int trainerId, Pageable pageable);

    Page<schedule> findByTrainerIdAndStatus(int trainerId, String status, Pageable pageable);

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

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("select s from schedule s where s.id = :id")
        Optional<schedule> findByIdForUpdate(@Param("id") int id);
}
