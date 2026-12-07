package test.gymbooking.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import test.gymbooking.Redis.RedisService;
import test.gymbooking.objects.users;
import test.gymbooking.repository.UserRepository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Properties;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailVerificationServiceTest {
    @Mock
    private RedisService redisService;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EmailVerificationService service;

    @Test
    void registerSendsHtmlVerificationEmailToTheProvidedAddress() throws Exception {
        MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
        ReflectionTestUtils.setField(service, "expirationMinutes", 10L);
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(objectMapper.writeValueAsString(any())).thenReturn(
                "{\"name\":\"Test User\",\"email\":\"user@example.com\",\"passwordHash\":\"encoded-password\"}");
        when(mailSender.createMimeMessage()).thenReturn(message);

        service.register("Test User", "user@example.com", "password123");

        org.mockito.ArgumentCaptor<String> codeCaptor =
                org.mockito.ArgumentCaptor.forClass(String.class);
        verify(redisService).setStringWithTTL(
                eq("email-verification:code:user@example.com"),
                codeCaptor.capture(),
                eq(10L),
                eq(TimeUnit.MINUTES)
        );
        message.saveChanges();
        assertThat(codeCaptor.getValue()).matches("\\d{6}");
        assertThat(message.getAllRecipients()[0].toString()).isEqualTo("user@example.com");
        assertThat(message.getContentType()).contains("text/html");
        assertThat(message.getContent().toString()).contains(codeCaptor.getValue());
        verify(mailSender).send(message);
    }

    @Test
    void registerRejectsAnExistingEmail() {
        when(userRepository.findByEmail("existing@example.com"))
                .thenReturn(Optional.of(new test.gymbooking.objects.users()));

        assertThatThrownBy(() -> service.register(
                "Test User", " Existing@Example.com ", "password123"))
                .isInstanceOf(ResponseStatusException.class)
                .matches(error -> ((ResponseStatusException) error).getStatusCode() == HttpStatus.CONFLICT);

        verify(redisService, never()).setStringWithTTL(
                any(String.class), any(String.class), any(Long.class), any());
        verify(mailSender, never()).send(any(MimeMessage.class));
    }

    @Test
    void verifyRejectsAnInvalidCode() {
        when(redisService.getString("email-verification:pending:user@example.com"))
                .thenReturn("{\"name\":\"Test\",\"email\":\"user@example.com\",\"passwordHash\":\"hash\"}");
        when(redisService.getString("email-verification:code:user@example.com"))
                .thenReturn("123456");

        assertThatThrownBy(() -> service.verify("USER@example.com", "654321"))
                .isInstanceOf(ResponseStatusException.class)
                .matches(error -> ((ResponseStatusException) error).getStatusCode() == HttpStatus.BAD_REQUEST);
    }

    @Test
    void verifySetsRegistrationDateWhenSavingUser() {
        ReflectionTestUtils.setField(service, "objectMapper", new ObjectMapper());
        when(redisService.getString("email-verification:pending:user@example.com"))
                .thenReturn("{\"name\":\"Test\",\"email\":\"user@example.com\",\"passwordHash\":\"hash\"}");
        when(redisService.getString("email-verification:code:user@example.com")).thenReturn("123456");
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(users.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.verify("user@example.com", "123456");

        assertThat(result.ngaytao()).isEqualTo(Date.valueOf(LocalDate.now()));
    }
}
