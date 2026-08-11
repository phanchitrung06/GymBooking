package test.gymbooking.Service;

import org.springframework.stereotype.Service;
import test.gymbooking.Dao.Daotrainer;
import test.gymbooking.Dao.Daousers;
import test.gymbooking.objects.trainer;
import test.gymbooking.objects.users;
import test.gymbooking.payload.LoginRequest;
import test.gymbooking.payload.LoginResponse;
import test.gymbooking.payload.RegisterRequest;
import test.gymbooking.payload.RegisterResponse;
import test.gymbooking.payload.UserProfileResponse;

import java.sql.Date;
import java.util.List;

@Service
public class AuthService {
    private final Daousers usersDao;
    private final Daotrainer trainerDao;

    public AuthService(Daousers usersDao, Daotrainer trainerDao) {
        this.usersDao = usersDao;
        this.trainerDao = trainerDao;
    }

    public LoginResponse login(LoginRequest request) {
        users user = usersDao.findbyemail(request.getEmail());
        if (user == null) {
            return new LoginResponse(
                    "Email not found",
                    null,
                   null,
                    null
            );
        }

        if (!user.getPassword().equals(request.getPassword())) {
            return new LoginResponse(
                    "Wrong password",
                    null,
                    null,
                    null
            );
        }

        trainer trainerProfile = null;
        if ("trainer".equalsIgnoreCase(user.getRole())) {
            trainerProfile = trainerDao.findByUserId(user.getId());
            if (trainerProfile == null) {
                return new LoginResponse(
                        "Trainer not found",
                        null,
                        null,
                        null
                );
            }
        }

        return new LoginResponse(
                "Login successful",
                user.getRole(),
                new UserProfileResponse(user.getId(), user.getName(), user.getEmail(), user.getRole()),
                trainerProfile
        );
    }

    public RegisterResponse register(RegisterRequest request) {
        // Check if email already exists
        users existingUser = usersDao.findbyemail(request.getEmail());
        if (existingUser != null) {
            return new RegisterResponse(
                    "Email already exists",
                    false,
                    null
            );
        }

        // Generate new ID (get max ID and add 1)
        List<users> allUsers = usersDao.getAll();
        int newId = 1;
        if (allUsers != null && !allUsers.isEmpty()) {
            newId = allUsers.stream()
                    .mapToInt(users::getId)
                    .max()
                    .orElse(0) + 1;
        }

        // Create new user
        Date today = new Date(System.currentTimeMillis());
        users newUser = new users(
                newId,
                request.getName(),
                request.getEmail(),
                request.getPassword(),
                today,
                request.getRole()
        );

        try {
            users registeredUser = usersDao.them(newUser);
            UserProfileResponse userProfile = new UserProfileResponse(
                    registeredUser.getId(),
                    registeredUser.getName(),
                    registeredUser.getEmail(),
                    registeredUser.getRole()
            );
            return new RegisterResponse(
                    "Registration successful",
                    true,
                    userProfile
            );
        } catch (Exception e) {
            return new RegisterResponse(
                    "Registration failed: " + e.getMessage(),
                    false,
                    null
            );
        }
    }
}
