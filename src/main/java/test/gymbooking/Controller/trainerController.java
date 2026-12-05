package test.gymbooking.Controller;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import test.gymbooking.Service.trainerServices;
import test.gymbooking.dto.TrainerDto;
import test.gymbooking.objects.trainer;
import test.gymbooking.Common.BaseController;
import test.gymbooking.Common.ApiResponse;
import test.gymbooking.Common.PageResponse;

@RequestMapping("/trainer")
@RestController
public class trainerController extends BaseController  {
    private final trainerServices se;
    public trainerController(trainerServices se)
    {
        this.se=se;
    }
    @GetMapping("/read")
    public ApiResponse<PageResponse<TrainerDto>> getAll(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable)
    {
        return createSuccessResponse(PageResponse.from(se.getAll(pageable)));
    }
    @GetMapping("/read/{id}")
    public ApiResponse<TrainerDto> getbyId( @PathVariable int id)
    {
        return createSuccessResponse(se.getbyId(id));
    }
    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<TrainerDto> them(@Valid @RequestBody trainer s)
    {
        return createSuccessResponse(se.them(s));
    }
    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<TrainerDto> capnhat(@PathVariable int id, @Valid @RequestBody trainer s)
    {
        return createSuccessResponse(se.capnhat(id,s));
    }
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> xoa(@PathVariable int id)
    {
        se.xoa(id);
        return createSuccessResponse(null);
    }


}
