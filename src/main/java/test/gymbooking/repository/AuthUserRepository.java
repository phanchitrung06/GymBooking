package test.gymbooking.repository;

import test.gymbooking.objects.users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuthUserRepository extends JpaRepository<users, Integer> {
    Optional<users> findByEmail(String email);
}