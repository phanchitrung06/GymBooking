package test.gymbooking.Controller;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import test.gymbooking.Service.usersServices;
import test.gymbooking.dto.UserDto;
import test.gymbooking.objects.users;
import test.gymbooking.Common.BaseController;
import test.gymbooking.Common.ApiResponse;
import test.gymbooking.Common.PageResponse;
@RequestMapping("/users")
@RestController
public class usersController extends BaseController {
    private final usersServices se;
    public usersController(usersServices se)
    {
        this.se=se;
    }
    @GetMapping("/read")
    public ApiResponse<PageResponse<UserDto>> getAll(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable)
    {
        return createSuccessResponse(PageResponse.from(se.getAll(pageable)));
    }
    @GetMapping("/read/{id}")
    public ApiResponse<UserDto> getbyId( @PathVariable int id)
    {
        return createSuccessResponse(se.getbyId(id));
    }
    @PostMapping("/create")
    public ApiResponse<UserDto> them(@Valid @RequestBody users s)
    {
        return createSuccessResponse(se.them(s));
    }
    @PutMapping("/update/{id}")
    public ApiResponse<UserDto> capnhat( @PathVariable int id, @Valid @RequestBody users s)
    {
        return createSuccessResponse(se.capnhat(id,s));
    }
    @DeleteMapping("/delete/{id}")
    public ApiResponse<Void> xoa(@PathVariable int id)
    {
        se.xoa(id);
        return createSuccessResponse(null);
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
