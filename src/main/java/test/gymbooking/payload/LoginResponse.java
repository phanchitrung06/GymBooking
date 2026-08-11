package test.gymbooking.payload;

import test.gymbooking.objects.trainer;

public class LoginResponse {
    private String message;
    private String role;
    private UserProfileResponse user;
    private trainer trainer;

    public LoginResponse(String message, String role, UserProfileResponse user, trainer trainer) {
        this.message = message;
        this.role = role;
        this.user = user;
        this.trainer = trainer;
    }

    public String getMessage() {
        return message;
    }

    public String getRole() {
        return role;
    }

    public UserProfileResponse getUser() {
        return user;
    }

    public trainer getTrainer() {
        return trainer;
    }
}
