package test.gymbooking.Service;

import org.springframework.stereotype.Service;
import test.gymbooking.Dao.Daousers;
import test.gymbooking.objects.users;

import java.util.List;

@Service
public class usersServices {
    private final Daousers dao;

    public usersServices(Daousers dao) {
        this.dao = dao;
    }
    public List<users> getAll()
    {
        return dao.getAll();
    }
    public users getbyId(int id)
    {
        return dao.getbyId(id);
    }
    public users them(users user)
    {
        return dao.them(user);
    }
    public users capnhat(int id,users user)
    {
        return dao.capnhat(id,user);
    }
    public void xoa(int id)
    {
         dao.xoa(id);
    }
    public void login(String email,String password)
    {
       users u= dao.findbyemail(email);
        if ( u== null) {
            throw new RuntimeException("User not found");
        }
        if (!u.getPassword().equals(password)) {
            throw new RuntimeException("Wrong password");
        }
    }
}
