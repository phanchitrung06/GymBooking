package test.gymbooking.objects;


import java.util.Date;

public class booking {
    private int id;
    private int userId;
    private int scheduleId;
    private String status;
    private Date createdAt;

    public booking() {
    }

    public booking(int id, int userId, int scheduleId, String status, java.sql.Date createAt) {
        this.id=id;
        this.userId=userId;
        this.scheduleId=scheduleId;
        this.status=status;
        this.createdAt=createAt;
    }

    // Getter
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getScheduleId() { return scheduleId; }
    public String getStatus() { return status; }
    public Date getCreatedAt() { return createdAt; }

    // Setter
    public void setId(int id) { this.id = id; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setScheduleId(int scheduleId) { this.scheduleId = scheduleId; }
    public void setStatus(String status) { this.status = status; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public void setCreatedAt(String createdAt) {
        this.createdAt = java.sql.Date.valueOf(createdAt);
    }
}
