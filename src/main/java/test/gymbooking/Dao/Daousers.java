package test.gymbooking.Dao;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import test.gymbooking.objects.users;

import java.util.List;

@Repository
public class Daousers implements Daointerface <users> {
    private final JdbcTemplate jdbcTemplate;

    public Daousers(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    public users them(users user)
    {
        try {
            String sql = "insert into users (name, email, password, ngaytao, role) values(?,?,?,?,?)";
            jdbcTemplate.update(sql, user.getName(), user.getEmail(), user.getPassword(), user.getNgaytao(), user.getRole());
            return user;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public users capnhat(int id, users user)
    {
        try {

            String sql = "update users set name=?,email=?,password=?,ngaytao=?,role=? where id=?";
            jdbcTemplate.update(sql, user.getName(), user.getEmail(), user.getPassword(), user.getNgaytao(), user.getRole(), id);
            user.setId(id);
            return user;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
    public void xoa (int id)
    {
        try {
            String sql = "delete from users where id=?";
            jdbcTemplate.update(sql, id);
        } catch (DataAccessException e) {
            throw new RuntimeException(e);
        }
    }
    public List<users> getAll()
    {
        try {
            String sql = "select * from users";
            return jdbcTemplate.query(sql, (rs, rowNum) ->
                    new users(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("password"),
                            rs.getDate("ngaytao"),
                            rs.getString("role")
                    )
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }



    ;
    public users getbyId(int id)
    {
        try {
            String sql = "select * from users where id=?";
            return jdbcTemplate.queryForObject(sql, (rs, rowNum) ->
                    new users(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("password"),
                            rs.getDate("ngaytao"),
                            rs.getString("role")
                    ), id
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    };

    public users findbyemail(String email)
    {
        try {
            String sql = "select * from users where email=?";
            return jdbcTemplate.queryForObject(sql, (rs, rowNum) ->
                    new users(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("password"),
                            rs.getDate("ngaytao"),
                            rs.getString("role")
                    ), email
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
