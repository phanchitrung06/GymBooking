package test.gymbooking.payload;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

import test.gymbooking.objects.trainer;
public class CreateSlotRequest
{
    private int trainerId;
    @NotNull(message = "Start time is required")
    private LocalDateTime startTime;
    @NotNull(message = "End time is required")
    private LocalDateTime endTime;

    public CreateSlotRequest() {
    }
    void CreateSlotRequest(int trainerId, LocalDateTime startTime, LocalDateTime endTime) {
        this.trainerId = trainerId;
        this.startTime = startTime;
        this.endTime = endTime;
    }
    void setTrainerId(int trainerId) {
        this.trainerId = trainerId;
    }
    void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
    void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
    int getTrainerId() {
        return trainerId;
    }
    LocalDateTime getStartTime() {
        return startTime;
    }
    LocalDateTime getEndTime() {
        return endTime;
    }

}