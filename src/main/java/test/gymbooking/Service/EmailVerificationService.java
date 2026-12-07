package test.gymbooking.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import test.gymbooking.Redis.RedisService;
import test.gymbooking.dto.UserDto;
import test.gymbooking.objects.users;
import test.gymbooking.repository.UserRepository;

import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

@Service
public class EmailVerificationService {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RedisService redisService;
    private final ObjectMapper objectMapper;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final UserRepository userRepository;

    @Value("${app.mail.from:}")
    private String fromAddress;

    @Value("${app.email-verification.expiration-minutes:10}")
    private long expirationMinutes;

    public EmailVerificationService(
            RedisService redisService,
            ObjectMapper objectMapper,
            PasswordEncoder passwordEncoder,
            JavaMailSender mailSender,
            UserRepository userRepository) {
        this.redisService = redisService;
        this.objectMapper = objectMapper;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.userRepository = userRepository;
    }

    public void register(String name, String email, String password) {
        String normalizedEmail = normalizeEmail(email);
        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }

        PendingRegistration pending = new PendingRegistration(
                name.trim(),
                normalizedEmail,
                passwordEncoder.encode(password)
        );
        storePendingRegistration(pending);
        sendVerificationCode(normalizedEmail);
    }

    public void resend(String email) {
        String normalizedEmail = normalizeEmail(email);
        if (redisService.getString(pendingKey(normalizedEmail)) == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No pending registration found for this email");
        }
        sendVerificationCode(normalizedEmail);
    }

    public UserDto verify(String email, String code) {
        String normalizedEmail = normalizeEmail(email);
        String pendingJson = redisService.getString(pendingKey(normalizedEmail));
        String storedCode = redisService.getString(codeKey(normalizedEmail));

        if (pendingJson == null || storedCode == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Verification code expired or not found");
        }
        if (!storedCode.equals(code)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid verification code");
        }

        PendingRegistration pending;
        try {
            pending = objectMapper.readValue(pendingJson, PendingRegistration.class);
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Invalid pending registration data");
        }

        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            redisService.delete(pendingKey(normalizedEmail));
            redisService.delete(codeKey(normalizedEmail));
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }

        users user = new users();
        user.setName(pending.name());
        user.setEmail(normalizedEmail);
        user.setPassword(pending.passwordHash());
        user.setRole("USER");
        user.setNgaytao(java.sql.Date.valueOf(LocalDate.now()));
        users saved = userRepository.save(user);

        redisService.delete(pendingKey(normalizedEmail));
        redisService.delete(codeKey(normalizedEmail));
        return UserDto.from(saved);
    }

    private void storePendingRegistration(PendingRegistration pending) {
        try {
            String pendingJson = objectMapper.writeValueAsString(pending);
            redisService.setStringWithTTL(
                    pendingKey(pending.email()),
                    pendingJson,
                    expirationMinutes,
                    TimeUnit.MINUTES
            );
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not create pending registration");
        }
    }

    private void sendVerificationCode(String email) {
        String code = String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));
        redisService.setStringWithTTL(codeKey(email), code, expirationMinutes, TimeUnit.MINUTES);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    false,
                    StandardCharsets.UTF_8.name()
            );
            if (fromAddress != null && !fromAddress.isBlank()) {
                helper.setFrom(fromAddress);
            }
            helper.setTo(email);
            helper.setSubject("Xác minh email - GymBooking");
            helper.setText("""
                    <!doctype html>
                    <html lang="vi">
                    <body style="margin:0;padding:32px 12px;background:#f3f4f6;font-family:Arial,sans-serif;color:#1f2937">
                      <div style="max-width:520px;margin:0 auto;padding:32px;background:#ffffff;border-radius:12px">
                        <h1 style="margin:0 0 20px;color:#2563eb;font-size:24px">Xác minh email</h1>
                        <p>Xin chào,</p>
                        <p>Nhập mã bên dưới để hoàn tất đăng ký GymBooking:</p>
                        <div style="margin:28px 0;padding:18px;text-align:center;background:#eff6ff;border-radius:8px">
                          <span style="font-size:32px;font-weight:bold;letter-spacing:8px;color:#1d4ed8">"""
                    + code + """
                          </span>
                        </div>
                        <p>Mã có hiệu lực trong <strong>"""
                    + expirationMinutes + """
                    phút</strong>.</p>
                        <p style="font-size:13px;color:#6b7280">Nếu bạn không yêu cầu đăng ký, hãy bỏ qua email này.</p>
                        <p style="margin-top:28px">GymBooking</p>
                      </div>
                    </body>
                    </html>
                    """, true);
            mailSender.send(message);
        } catch (MessagingException | MailException exception) {
            redisService.delete(codeKey(email));
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not send verification email", exception);
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String codeKey(String email) {
        return "email-verification:code:" + email;
    }

    private String pendingKey(String email) {
        return "email-verification:pending:" + email;
    }

    private record PendingRegistration(String name, String email, String passwordHash) {
    }
}
