package test.gymbooking.Dao;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import test.gymbooking.objects.trainer;


import java.util.List;
@Repository
public class Daotrainer implements Daointerface<trainer> {
    private final JdbcTemplate jdbcTemplate;

    public Daotrainer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    public trainer them(trainer traine)
    {

        try {

            String sql = "insert into trainer values(?,?,?,?)";
            jdbcTemplate.update(sql, traine.getId(), traine.getUser_id(), traine.getExp(), traine.getGiatien());
            return traine;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
    public trainer capnhat(int id, trainer traine)
    {
        try {
            String sql = "update trainer set user_id=?,exp=?,giatien=? where id=?";
            jdbcTemplate.update(sql, traine.getUser_id(), traine.getExp(), traine.getGiatien(), id);
            traine.setId(id);
            return traine;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
    public void xoa (int id)
    {
        try {
            String sql = "delete from trainer where id=?";
            jdbcTemplate.update(sql, id);
        } catch (DataAccessException e) {
            throw new RuntimeException(e);
        }
    }
    public List<trainer> getAll()
    {
        try {
            String sql = "select * from trainer";
            return jdbcTemplate.query(sql, (rs, rowNum) ->
                    new trainer(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getString("exp"),
                            rs.getFloat("giatien")

                    )
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    };

    public trainer getbyId(int id)
    {
        try {
            String sql = "select * from trainer where id=?";
            List<trainer> result = jdbcTemplate.query(sql, new Object[]{id}, (rs, rowNum) ->
                    new trainer(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getString("exp"),
                            rs.getFloat("giatien")

                    )
            );
            return result.isEmpty() ? null : result.get(0);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public trainer findByUserId(int userId)
    {
        try {
            String sql = "select * from trainer where user_id=?";
            List<trainer> result = jdbcTemplate.query(sql, new Object[]{userId}, (rs, rowNum) ->
                    new trainer(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getString("exp"),
                            rs.getFloat("giatien")

                    )
            );
            return result.isEmpty() ? null : result.get(0);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
