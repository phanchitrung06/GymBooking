package test.gymbooking.dto;

import test.gymbooking.objects.users;

import java.util.Date;

public record UserDto(
        Integer id,
        String name,
        String email,
        Date ngaytao,
        String role) {

    public static UserDto from(users entity) {
        return entity == null ? null : new UserDto(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getNgaytao(),
                entity.getRole()
        );
    }
}
