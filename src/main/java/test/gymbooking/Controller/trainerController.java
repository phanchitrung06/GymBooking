package test.gymbooking.Controller;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import test.gymbooking.Service.trainerServices;
import test.gymbooking.objects.trainer;


import java.util.List;
@RequestMapping("/trainer")
@RestController
public class trainerController {
    private final trainerServices se;
    public trainerController(trainerServices se)
    {
        this.se=se;
    }
    @GetMapping("/read")
    public List<trainer>getAll()
    {
        return se.getAll();
    }
    @GetMapping("/read/{id}")
    public trainer getbyId( @PathVariable int id)
    {
        return se.getbyId(id);
    }
    @PostMapping("/create")
    public trainer them(@Valid @RequestBody trainer s)
    {
        return se.them(s);
    }
    @PutMapping("/update/{id}")
    public trainer capnhat( @PathVariable int id, @Valid @RequestBody trainer s)
    {
        return se.capnhat(id,s);
    }
    @DeleteMapping("/delete/{id}")
    public void xoa(@PathVariable int id)
    {
        se.xoa(id);
    }


}
