package test.gymbooking.objects;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import java.util.Date;

@Entity
@Table(name = "booking")
public class booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "user_id")
    private int userId;

    @Column(name = "schedule_id")
    private int scheduleId;

    @Column(name = "status")
    private String status;

    @Temporal(TemporalType.DATE)
    @Column(name = "ngaytao")
    private Date createdAt;

    public booking() {
    }

    public booking(Integer id, int userId, int scheduleId, String status, java.sql.Date createAt) {
        this.id=id;
        this.userId=userId;
        this.scheduleId=scheduleId;
        this.status=status;
        this.createdAt=createAt;
    }

    // Getter
    public Integer getId() { return id; }
    public int getUserId() { return userId; }
    public int getScheduleId() { return scheduleId; }
    public String getStatus() { return status; }
    public Date getCreatedAt() { return createdAt; }

    // Setter
    public void setId(Integer id) { this.id = id; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setScheduleId(int scheduleId) { this.scheduleId = scheduleId; }
    public void setStatus(String status) { this.status = status; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public void setCreatedAt(String createdAt) {
        this.createdAt = java.sql.Date.valueOf(createdAt);
    }
}
