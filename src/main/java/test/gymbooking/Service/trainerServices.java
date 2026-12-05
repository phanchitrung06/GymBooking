package test.gymbooking.Service;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import test.gymbooking.dto.TrainerDto;
import test.gymbooking.objects.trainer;
import test.gymbooking.repository.TrainerRepository;

@Service
public class trainerServices {
    private final TrainerRepository repository;

    public trainerServices(TrainerRepository repository) {
        this.repository = repository;
    }
    public Page<TrainerDto> getAll(Pageable pageable)
    {
        return repository.findAll(pageable).map(TrainerDto::from);
    }
    public TrainerDto getbyId(int id)
    {
        return TrainerDto.from(repository.findById(id).orElse(null));
    }
    public TrainerDto them(trainer user)
    {
        user.setId(null);
        return TrainerDto.from(repository.save(user));
    }
    public TrainerDto capnhat(int id,trainer user)
    {
        user.setId(id);
        return TrainerDto.from(repository.existsById(id) ? repository.save(user) : user);
    }
    public void xoa(int id)
    {
        repository.deleteById(id);
    }
}
