package test.gymbooking.objects;



import java.sql.Date;
import java.time.LocalDateTime;

public class schedule {
    private int id;
    private int trainerId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;

    public schedule( int trainerId, LocalDateTime startime,LocalDateTime endTime,String status) {
     
        this.trainerId=trainerId;
        this.startTime=startime;
        this.endTime=endTime;
        this.status=status;
    }
    public schedule() {
    }   
public schedule(int id, int trainerId, LocalDateTime startTime, LocalDateTime endTime, String status) {
        this.id = id;
        this.trainerId = trainerId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }
    // Getter
    public int getId() { return id; }
    public int getTrainerId() { return trainerId; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public String getStatus() { return status; }

    // Setter
    public void setId(int id) { this.id = id; }
    public void setTrainerId(int trainerId) { this.trainerId = trainerId; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public void setStatus(String status) { this.status = status; }
}
