package test.gymbooking.Controller;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import test.gymbooking.Service.usersServices;
import test.gymbooking.objects.users;

import java.util.List;
@RequestMapping("/users")
@RestController
public class usersController {
    private final usersServices se;
    public usersController(usersServices se)
    {
        this.se=se;
    }
    @GetMapping("/read")
    public List<users>getAll()
    {
        return se.getAll();
    }
    @GetMapping("/read/{id}")
    public users getbyId( @PathVariable int id)
    {
        return se.getbyId(id);
    }
    @PostMapping("/create")
    public users them(@Valid @RequestBody users s)
    {
        return se.them(s);
    }
    @PutMapping("/update/{id}")
    public users capnhat( @PathVariable int id, @Valid @RequestBody users s)
    {
        return se.capnhat(id,s);
    }
    @DeleteMapping("/delete/{id}")
    public void xoa(@PathVariable int id)
    {
        se.xoa(id);
    }

//    @GetMapping("/search/{name}")
//    public List<users>timkiem( @PathVariable String name)
//    {
//        return se.timkiem(name);
//    }
//    @GetMapping("/pagination/{limit}/{offset}")
//    public List<Sinhvien>phantrang(@PathVariable int limit, @PathVariable int offset )
//    {
//        return se.phantrang(limit,offset);
//    }
}
