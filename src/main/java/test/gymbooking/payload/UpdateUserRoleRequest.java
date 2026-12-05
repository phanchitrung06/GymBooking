package test.gymbooking.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record UpdateUserRoleRequest(
        @NotBlank
        @Pattern(regexp = "USER|TRAINER|ADMIN")
        String role,
        String exp,
        @Positive Float giatien) {
}
