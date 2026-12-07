package test.gymbooking.objects;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "schedule")
public class schedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "trainer_id")
    private int trainerId;

    @Column(name = "starttime")
    private LocalDateTime startTime;

    @Column(name = "endtime")
    private LocalDateTime endTime;

    @Column(name = "status")
    private String status;

    public schedule( int trainerId, LocalDateTime startime,LocalDateTime endTime,String status) {
     
        this.trainerId=trainerId;
        this.startTime=startime;
        this.endTime=endTime;
        this.status=status;
    }
    public schedule() {
    }   
public schedule(Integer id, int trainerId, LocalDateTime startTime, LocalDateTime endTime, String status) {
        this.id = id;
        this.trainerId = trainerId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }
    // Getter
    public Integer getId() { return id; }
    public int getTrainerId() { return trainerId; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public String getStatus() { return status; }

    // Setter
    public void setId(Integer id) { this.id = id; }
    public void setTrainerId(int trainerId) { this.trainerId = trainerId; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public void setStatus(String status) { this.status = status; }
}
