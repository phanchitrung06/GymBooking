package test.gymbooking.Controller;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import test.gymbooking.Service.usersServices;
import test.gymbooking.dto.UserDto;
import test.gymbooking.objects.users;
import test.gymbooking.Common.BaseController;
import test.gymbooking.Common.ApiResponse;
import test.gymbooking.Common.PageResponse;
import test.gymbooking.payload.UpdateUserRoleRequest;
@RequestMapping("/users")
@RestController
public class usersController extends BaseController {
    private final usersServices se;
    public usersController(usersServices se)
    {
        this.se=se;
    }
    @GetMapping("/read")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PageResponse<UserDto>> getAll(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable)
    {
        return createSuccessResponse(PageResponse.from(se.getAll(pageable)));
    }
    @GetMapping("/read/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserDto> getbyId( @PathVariable int id)
    {
        return createSuccessResponse(se.getbyId(id));
    }
    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserDto> them(@Valid @RequestBody users s)
    {
        return createSuccessResponse(se.them(s));
    }
    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserDto> capnhat( @PathVariable int id, @Valid @RequestBody users s)
    {
        return createSuccessResponse(se.capnhat(id,s));
    }
    @PutMapping("/role/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserDto> updateRole(
            @PathVariable int id,
            @Valid @RequestBody UpdateUserRoleRequest request)
    {
        return createSuccessResponse(se.updateRole(id, request.role(), request.exp(), request.giatien()));
    }
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> xoa(@PathVariable int id)
    {
        se.xoa(id);
        return createSuccessResponse(null);
    }


}
