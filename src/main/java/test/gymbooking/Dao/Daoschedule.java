package test.gymbooking.Dao;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import test.gymbooking.objects.booking;
import test.gymbooking.objects.schedule;

import java.util.List;
@Repository
public class Daoschedule implements Daointerface <schedule> {
        private final JdbcTemplate jdbcTemplate;

    public Daoschedule(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public schedule them(schedule sch)
    {
        try {
            String sql = "insert into schedule (trainerId, startime, endtime, status) values(?,?,?,?)";
            jdbcTemplate.update(sql, sch.getTrainerId(), sch.getStartTime(), sch.getEndTime(), sch.getStatus());
            return sch;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public schedule capnhat(int id, schedule sch)
    {
        try {
            String sql = "update schedule set trainerId=?,startime=?,endtime=?,status=? where id=?";
            jdbcTemplate.update(sql, sch.getTrainerId(), sch.getStartTime(), sch.getEndTime(), sch.getStatus(), id);
            sch.setId(id);
            return sch;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public void xoa (int id)
    {
        try {
            String sql = "delete from schedule where id=?";
            jdbcTemplate.update(sql, id);
        } catch (DataAccessException e) {
            throw new RuntimeException(e);
        }
    }
    public List<schedule> getAll()
    {
        try {


            String sql = "select * from schedule";
            return jdbcTemplate.query(sql, (rs, rowNum) ->
                    new schedule(
                            rs.getInt("id"),
                            rs.getInt("trainerId"),
                            rs.getTimestamp("startime").toLocalDateTime(),
                            rs.getTimestamp("endtime").toLocalDateTime(),
                            rs.getString("status")

                    )
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public schedule getbyId(int id)
    {
        try {
            String sql = "select * from schedule where id=?";
            List<schedule> result = jdbcTemplate.query(sql, (rs, rowNum) ->
                    new schedule(
                            rs.getInt("id"),
                            rs.getInt("trainerId"),
                            rs.getTimestamp("startime").toLocalDateTime(),
                            rs.getTimestamp("endtime").toLocalDateTime(),
                            rs.getString("status")

                    ), id
            );
            return result.isEmpty() ? null : result.get(0);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public List<schedule> getbyTrainerId(int trainerId)
    {
        try{
            String sql="select * from schedule where trainerId=?";
            return jdbcTemplate.query(sql,(rs,rowNum)->
                    new schedule(
                            rs.getInt("id"),
                            rs.getInt("trainerId"),
                            rs.getTimestamp("startime").toLocalDateTime(),
                            rs.getTimestamp("endtime").toLocalDateTime(),
                            rs.getString("status")
                    ),trainerId
            );
        }catch(Exception e)
        {
            throw new RuntimeException(e);
        }
    }
     public List<schedule> getAvailableSlots(int trainerId)
    {
        try{
            String sql="select * from schedule where trainerId=? and status='available'";
            return jdbcTemplate.query(sql,(rs,rowNum)->
                    new schedule(
                            rs.getInt("id"),
                            rs.getInt("trainerId"),
                            rs.getTimestamp("startime").toLocalDateTime(),
                            rs.getTimestamp("endtime").toLocalDateTime(),
                            rs.getString("status")
                    ),trainerId
            );
        }catch(Exception e)
        {
            throw new RuntimeException(e);
        }
    }
       public List<schedule> getBookedSlots(int trainerId)
    {
        try{
            String sql="select * from schedule where trainerId=? and status='booked'";
            return jdbcTemplate.query(sql,(rs,rowNum)->
                    new schedule(
                            rs.getInt("id"),
                            rs.getInt("trainerId"),
                            rs.getTimestamp("startime").toLocalDateTime(),
                            rs.getTimestamp("endtime").toLocalDateTime(),
                            rs.getString("status")
                    ),trainerId
            );
        }catch(Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    public boolean hasTimeConflict(int trainerId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime)
    {
        try{
            String sql="select * from schedule where trainerId=?";
            List<schedule> slots = jdbcTemplate.query(sql,(rs,rowNum)->
                    new schedule(
                            rs.getInt("id"),
                            rs.getInt("trainerId"),
                            rs.getTimestamp("startime").toLocalDateTime(),
                            rs.getTimestamp("endtime").toLocalDateTime(),
                            rs.getString("status")
                    ),trainerId
            );
            
            // Check if new slot overlaps with any existing slot
            for(schedule slot : slots) {
                // Two time ranges overlap if: newStart < existingEnd AND newEnd > existingStart
                if(startTime.isBefore(slot.getEndTime()) && endTime.isAfter(slot.getStartTime())) {
                    return true; // Conflict found
                }
            }
            return false; // No conflict
        }catch(Exception e)
        {
            throw new RuntimeException(e);
        }
    }
}
