package test.gymbooking.Service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import test.gymbooking.dto.UserDto;
import test.gymbooking.objects.users;
import test.gymbooking.repository.UserRepository;

import java.util.List;

@Service
public class usersServices {
    private final UserRepository repository;

    public usersServices(UserRepository repository) {
        this.repository = repository;
    }
    @Cacheable(value = "user", key = "'all'",unless = "#result==null")
    public List<UserDto> getAll()
    {
        simulateDatabaseDelay(200);
        return repository.findAll().stream().map(UserDto::from).toList();
    }

    public UserDto getbyId(int id)
    {
        return UserDto.from(repository.findById(id).orElse(null));
    }
    public UserDto them(users user)
    {
        user.setId(null);
        return UserDto.from(repository.save(user));
    }
    public UserDto capnhat(int id,users user)
    {
        user.setId(id);
        return UserDto.from(repository.existsById(id) ? repository.save(user) : user);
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
