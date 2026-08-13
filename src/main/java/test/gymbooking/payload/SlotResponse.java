package test.gymbooking.payload;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
public class SlotResponse
{
    private int id;
    private int trainerId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    public SlotResponse() {
    }
    public SlotResponse(int id, int trainerId, LocalDateTime startTime, LocalDateTime endTime, String status) {
        this.id = id;
        this.trainerId = trainerId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }
    public int getId() {
        return id;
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
    public String getStatus() {
        return status;
    }
    public void setId(int id) {
        this.id = id;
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
    public void setStatus(String status) {
        this.status = status;
    }

}