package test.gymbooking.Service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import test.gymbooking.dto.UserDto;
import test.gymbooking.objects.trainer;
import test.gymbooking.objects.users;
import test.gymbooking.repository.TrainerRepository;
import test.gymbooking.repository.UserRepository;

import java.util.Set;

@Service
public class usersServices {
    private static final Set<String> ALLOWED_ROLES = Set.of("USER", "TRAINER", "ADMIN");

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final TrainerRepository trainerRepository;

    public usersServices(UserRepository repository, PasswordEncoder passwordEncoder, TrainerRepository trainerRepository) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.trainerRepository = trainerRepository;
    }
    @Cacheable(value = "user", key = "'v2:all:' + #root.args[0].pageNumber + ':' + #root.args[0].pageSize + ':' + #root.args[0].sort", unless = "#result==null")
    public Page<UserDto> getAll(Pageable pageable)
    {
        return repository.findAll(pageable).map(UserDto::from);
    }

    public UserDto getbyId(int id)
    {
        return UserDto.from(repository.findById(id).orElse(null));
    }
    @CacheEvict(value = "user", allEntries = true)
    public UserDto them(users user)
    {
        String normalizedEmail = user.getEmail().trim().toLowerCase();
        if (repository.findByEmail(normalizedEmail).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        user.setId(null);
        user.setEmail(normalizedEmail);
        user.setRole("USER");
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return UserDto.from(repository.save(user));
    }
    @CacheEvict(value = "user", allEntries = true)
    public UserDto capnhat(int id,users user)
    {
        users existingUser = repository.findById(id).orElse(null);
        if (existingUser == null) {
            user.setId(id);
            return UserDto.from(user);
        }

        user.setId(id);
        user.setRole(existingUser.getRole());
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            user.setPassword(existingUser.getPassword());
        } else {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        return UserDto.from(repository.save(user));
    }
    @Transactional
    @CacheEvict(value = "user", allEntries = true)
    public UserDto updateRole(int id, String role, String exp, Float giatien)
    {
        if (role == null || !ALLOWED_ROLES.contains(role)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role must be USER, TRAINER, or ADMIN");
        }
        if ("TRAINER".equals(role)
                && (exp == null || exp.isBlank() || giatien == null || !Float.isFinite(giatien) || giatien <= 0)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Trainer role requires experience and a positive price"
            );
        }

        users existingUser = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if ("TRAINER".equals(role)) {
            trainer trainerProfile = trainerRepository.findByUserId(id)
                    .orElseGet(() -> new trainer(null, id, exp.trim(), giatien));
            trainerProfile.setExp(exp.trim());
            trainerProfile.setGiatien(giatien);
            trainerRepository.save(trainerProfile);
        }

        existingUser.setRole(role);
        return UserDto.from(repository.save(existingUser));
    }
    @CacheEvict(value = "user", allEntries = true)
    public void xoa(int id)
    {
         repository.deleteById(id);
    }
    private void simulateDatabaseDelay(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
