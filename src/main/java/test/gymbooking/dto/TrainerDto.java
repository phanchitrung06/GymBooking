package test.gymbooking.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import test.gymbooking.objects.trainer;

public record TrainerDto(
        Integer id,
        @JsonProperty("user_id") int userId,
        String exp,
        float giatien) {

    public static TrainerDto from(trainer entity) {
        return entity == null ? null : new TrainerDto(
                entity.getId(),
                entity.getUser_id(),
                entity.getExp(),
                entity.getGiatien()
        );
    }
}
