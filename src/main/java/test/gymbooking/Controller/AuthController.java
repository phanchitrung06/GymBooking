package test.gymbooking.Controller;

import jakarta.validation.Valid;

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
import test.gymbooking.Security.Jwt.JwtService;
import test.gymbooking.payload.LoginRequest;
import test.gymbooking.objects.users;
import java.util.Map;
import test.gymbooking.Service.RefreshTokenService;
import test.gymbooking.objects.RefreshToken;
import test.gymbooking.repository.AuthUserRepository;
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreskhTokenService;
    private final AuthUserRepository authUserRepository;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService,
                          RefreshTokenService refreskhTokenService,
                          AuthUserRepository authUserRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreskhTokenService = refreskhTokenService;
        this.authUserRepository = authUserRepository;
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
        RefreshToken refreshToken = refreskhTokenService.createRefreshToken(user.getId());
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

        RefreshToken refreshToken = refreskhTokenService.findByToken(refreshTokenStr)
                .orElseThrow(() -> new RuntimeException("Refresh don't exist"));

        if (refreshToken.isRevoked()) {
            throw new RuntimeException("Refresh token revoked");
        }

        RefreshToken verifiedToken = refreskhTokenService.verifyExpiration(refreshToken);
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
        refreskhTokenService.revokeAllUserToken(user.getId());
        return ApiResponse.success(Map.of("message", "Logout Successfully"));
    }
}
