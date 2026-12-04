package test.gymbooking.Service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import test.gymbooking.dto.UserDto;
import test.gymbooking.objects.users;
import test.gymbooking.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class usersServices {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public usersServices(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }
    @Cacheable(value = "user", key = "'all'",unless = "#result==null")
    public List<UserDto> getAll()
    {
        return repository.findAll().stream()
                .map(UserDto::from)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public UserDto getbyId(int id)
    {
        return UserDto.from(repository.findById(id).orElse(null));
    }
    public UserDto them(users user)
    {
        user.setId(null);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return UserDto.from(repository.save(user));
    }
    public UserDto capnhat(int id,users user)
    {
        users existingUser = repository.findById(id).orElse(null);
        if (existingUser == null) {
            user.setId(id);
            return UserDto.from(user);
        }

        user.setId(id);
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            user.setPassword(existingUser.getPassword());
        } else {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        return UserDto.from(repository.save(user));
    }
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
