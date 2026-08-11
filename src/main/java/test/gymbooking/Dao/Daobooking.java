package test.gymbooking.Dao;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import test.gymbooking.objects.booking;

import java.util.List;
@Repository
public class Daobooking implements Daointerface <booking> {
    private final JdbcTemplate jdbcTemplate;

    public Daobooking(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    public booking them(booking booking)
    {
        try {
            String sql = "insert into booking (userId, scheduleId, status, createAt) values(?,?,?,?)";
            jdbcTemplate.update(sql, booking.getUserId(), booking.getScheduleId(), booking.getStatus(), booking.getCreatedAt());
            return booking;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
    public booking  capnhat(int id, booking booking)
    {
        try {
            String sql = "update booking set userId=?,scheduleId=?,status=?,createAt=? where id=?";
            jdbcTemplate.update(sql, booking.getUserId(), booking.getScheduleId(), booking.getStatus(), booking.getCreatedAt(), id);
            booking.setId(id);
            return booking;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public void xoa (int id)
    {
        try {
            String sql = "delete from booking where id=?";
            jdbcTemplate.update(sql, id);
        } catch (DataAccessException e) {
            throw new RuntimeException(e);
        }
    }
    public List<booking> getAll()
    {
        try {
            String sql = "select * from booking";
            return jdbcTemplate.query(sql, (rs, rowNum) ->
                    new booking(
                            rs.getInt("id"),
                            rs.getInt("userId"),
                            rs.getInt("scheduleId"),
                            rs.getString("status"),
                            rs.getDate("createAt")

                    )
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }




    public booking getbyId(int id)
    {
        try {
            String sql = "select * from booking where id=?";
            List<booking> result = jdbcTemplate.query(sql, (rs, rowNum) ->
                    new booking(
                            rs.getInt("id"),
                            rs.getInt("userId"),
                            rs.getInt("scheduleId"),
                            rs.getString("status"),
                            rs.getDate("createAt")
                    ), id
            );
            return result.isEmpty() ? null : result.get(0);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public List<booking> getByUserId(int userId)
    {
        try {
            String sql = "select * from booking where userId=?";
            return jdbcTemplate.query(sql, (rs, rowNum) ->
                    new booking(
                            rs.getInt("id"),
                            rs.getInt("userId"),
                            rs.getInt("scheduleId"),
                            rs.getString("status"),
                            rs.getDate("createAt")
                    ), userId
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public List<booking> getByScheduleId(int scheduleId)
    {
        try {
            String sql = "select * from booking where scheduleId=?";
            return jdbcTemplate.query(sql, (rs, rowNum) ->
                    new booking(
                            rs.getInt("id"),
                            rs.getInt("userId"),
                            rs.getInt("scheduleId"),
                            rs.getString("status"),
                            rs.getDate("createAt")
                    ), scheduleId
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
