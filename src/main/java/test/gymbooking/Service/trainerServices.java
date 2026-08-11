package test.gymbooking.Service;

import org.springframework.stereotype.Service;
import test.gymbooking.Dao.Daotrainer;
import test.gymbooking.objects.trainer;

import java.util.List;
@Service
public class trainerServices {
    private final Daotrainer dao;

    public trainerServices(Daotrainer dao) {
        this.dao = dao;
    }
    public List<trainer> getAll()
    {
        return dao.getAll();
    }
    public trainer getbyId(int id)
    {
        return dao.getbyId(id);
    }
    public trainer them(trainer user)
    {
        return dao.them(user);
    }
    public trainer capnhat(int id,trainer user)
    {
        return dao.capnhat(id,user);
    }
    public void xoa(int id)
    {
        dao.xoa(id);
    }
    public void login(String email,String password)
    {

    }
}
