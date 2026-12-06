package test.gymbooking.Controller;

import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import test.gymbooking.Common.ApiResponse;
import test.gymbooking.Service.EmailVerificationService;
import test.gymbooking.Service.RefreshTokenService;
import test.gymbooking.Security.Jwt.JwtService;
import test.gymbooking.dto.UserDto;
import test.gymbooking.objects.RefreshToken;
import test.gymbooking.objects.users;
import test.gymbooking.repository.AuthUserRepository;
import test.gymbooking.payload.LoginRequest;
import test.gymbooking.payload.RegisterRequest;
import test.gymbooking.payload.ResendVerificationRequest;
import test.gymbooking.payload.VerifyEmailRequest;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final AuthUserRepository authUserRepository;
    private final EmailVerificationService emailVerificationService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService,
                          RefreshTokenService refreshTokenService,
                          AuthUserRepository authUserRepository,
                          EmailVerificationService emailVerificationService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.authUserRepository = authUserRepository;
        this.emailVerificationService = emailVerificationService;
    }

    @PostMapping("/register")
    public ApiResponse<Map<String, String>> register(@Valid @RequestBody RegisterRequest request) {
        emailVerificationService.register(request.name(), request.email(), request.password());
        return ApiResponse.success(Map.of(
                "message", "Verification code sent to " + request.email().trim().toLowerCase()
        ));
    }

    @PostMapping("/verify-email")
    public ApiResponse<UserDto> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        return ApiResponse.success(emailVerificationService.verify(request.email(), request.code()));
    }

    @PostMapping("/resend-verification")
    public ApiResponse<Map<String, String>> resendVerification(
            @Valid @RequestBody ResendVerificationRequest request) {
        emailVerificationService.resend(request.email());
        return ApiResponse.success(Map.of("message", "Verification code resent"));
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, String>> login(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.username(),
                        loginRequest.password()
                )
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        users user = authUserRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not exist"));

        String accessToken = jwtService.generateToken(userDetails);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());
        return ApiResponse.success(Map.of(
                "accessToken", accessToken,
                "refreshToken", refreshToken.getToken()
        ));
    }

    @PostMapping("/refresh-token")
    public ApiResponse<Map<String, String>> refreshToken(@RequestBody Map<String, String> request) {
        String refreshTokenStr = request.get("refreshToken");
        if (refreshTokenStr == null) {
            throw new RuntimeException("Refresh token not null");
        }

        RefreshToken refreshToken = refreshTokenService.findByToken(refreshTokenStr)
                .orElseThrow(() -> new RuntimeException("Refresh don't exist"));

        if (refreshToken.isRevoked()) {
            throw new RuntimeException("Refresh token revoked");
        }

        RefreshToken verifiedToken = refreshTokenService.verifyExpiration(refreshToken);
        users verifiedUser = verifiedToken.getUser();
        UserDetails userDetails = User.withUsername(verifiedUser.getEmail())
                .password(verifiedUser.getPassword())
                .roles(verifiedUser.getRole())
                .build();
        String newAccessToken = jwtService.generateToken(userDetails);

        return ApiResponse.success(Map.of("accessToken", newAccessToken));
    }
    @PostMapping("/logout")
    public ApiResponse<Map<String, String>> logout(@RequestHeader("Authorization") String authorization) {
        String token = authorization.substring(7);
        String username = jwtService.extractUsername(token);
        users user = authUserRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        refreshTokenService.revokeAllUserToken(user.getId());
        return ApiResponse.success(Map.of("message", "Logout Successfully"));
    }
}
