package test.gymbooking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import test.gymbooking.objects.users;

import java.util.Optional;

public interface UserRepository extends JpaRepository<users, Integer> {
    Optional<users> findByEmail(String email);
}
