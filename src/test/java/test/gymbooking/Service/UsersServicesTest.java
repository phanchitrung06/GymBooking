package test.gymbooking.Service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import test.gymbooking.objects.users;
import test.gymbooking.objects.trainer;
import test.gymbooking.repository.TrainerRepository;
import test.gymbooking.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsersServicesTest {

    @Mock
    private UserRepository repository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private usersServices service;

    @Test
    void registrationAlwaysAssignsUserRoleAndEncodesPassword() {
        users request = new users(99, "Test User", "user@example.com", "plain-password", null, "ADMIN");
        when(passwordEncoder.encode("plain-password")).thenReturn("encoded-password");
        when(repository.save(any(users.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.them(request);

        assertThat(result.id()).isNull();
        assertThat(result.role()).isEqualTo("USER");
        assertThat(request.getPassword()).isEqualTo("encoded-password");
        verify(repository).save(request);
    }

    @Test
    void updatePreservesExistingRoleWhenRequestAttemptsToChangeIt() {
        users existingUser = new users(5, "Existing User", "existing@example.com",
                "stored-password", null, "TRAINER");
        users request = new users(null, "Updated User", "updated@example.com",
                "", null, "ADMIN");
        when(repository.findById(5)).thenReturn(Optional.of(existingUser));
        when(repository.save(any(users.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.capnhat(5, request);

        assertThat(result.role()).isEqualTo("TRAINER");
        assertThat(request.getRole()).isEqualTo("TRAINER");
        assertThat(request.getPassword()).isEqualTo("stored-password");
        verify(repository).save(request);
    }

    @Test
    void updateRoleChangesAnExistingUsersRole() {
        users existingUser = new users(5, "Existing User", "existing@example.com",
                "stored-password", null, "USER");
        when(repository.findById(5)).thenReturn(Optional.of(existingUser));
        when(repository.save(existingUser)).thenReturn(existingUser);
        when(trainerRepository.findByUserId(5)).thenReturn(Optional.empty());
        when(trainerRepository.save(any(trainer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.updateRole(5, "TRAINER", "5 years", 300000f);

        assertThat(result.role()).isEqualTo("TRAINER");
        org.mockito.ArgumentCaptor<trainer> profileCaptor = org.mockito.ArgumentCaptor.forClass(trainer.class);
        verify(trainerRepository).save(profileCaptor.capture());
        assertThat(profileCaptor.getValue().getUser_id()).isEqualTo(5);
        assertThat(profileCaptor.getValue().getExp()).isEqualTo("5 years");
        assertThat(profileCaptor.getValue().getGiatien()).isEqualTo(300000f);
        verify(repository).save(existingUser);
    }

    @Test
    void updateRoleUpdatesAnExistingTrainerProfileInsteadOfCreatingAnother() {
        users existingUser = new users(5, "Existing User", "existing@example.com",
                "stored-password", null, "TRAINER");
        trainer existingProfile = new trainer(8, 5, "2 years", 200000f);
        when(repository.findById(5)).thenReturn(Optional.of(existingUser));
        when(repository.save(existingUser)).thenReturn(existingUser);
        when(trainerRepository.findByUserId(5)).thenReturn(Optional.of(existingProfile));
        when(trainerRepository.save(existingProfile)).thenReturn(existingProfile);

        service.updateRole(5, "TRAINER", "6 years", 350000f);

        assertThat(existingProfile.getExp()).isEqualTo("6 years");
        assertThat(existingProfile.getGiatien()).isEqualTo(350000f);
        verify(trainerRepository).save(existingProfile);
    }

    @Test
    void updateRoleRejectsUnsupportedRoles() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> service.updateRole(5, "ROOT", null, null))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Role must be USER, TRAINER, or ADMIN");
    }

    @Test
    void updateRoleRequiresTrainerProfileDetails() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> service.updateRole(5, "TRAINER", null, null))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Trainer role requires experience and a positive price");
    }
}
