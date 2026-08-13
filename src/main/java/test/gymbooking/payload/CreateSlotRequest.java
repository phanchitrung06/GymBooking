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
    public CreateSlotRequest(int trainerId, LocalDateTime startTime, LocalDateTime endTime) {
        this.trainerId = trainerId;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public void setTrainerId(int trainerId) {
        this.trainerId = trainerId;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public int getTrainerId() {
        return trainerId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

}