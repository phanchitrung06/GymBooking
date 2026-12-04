package test.gymbooking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import test.gymbooking.objects.trainer;

import java.util.Optional;

public interface TrainerRepository extends JpaRepository<trainer, Integer> {
    @Query("select t from trainer t where t.user_id = :userId")
    Optional<trainer> findByUserId(@Param("userId") int userId);
}
