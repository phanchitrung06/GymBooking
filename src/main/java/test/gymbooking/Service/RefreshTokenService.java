package test.gymbooking.Service;

import test.gymbooking.objects.RefreshToken;
import test.gymbooking.objects.users;
import test.gymbooking.repository.AuthUserRepository;
import test.gymbooking.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;


@Service
public class RefreshTokenService {

    @Value("${jwt.refresh-expiration}")
    private Long refreshTokenExpirationMs;

    private final RefreshTokenRepository refreshTokenRepository;

    private final AuthUserRepository authUserRepository;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            AuthUserRepository authUserRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.authUserRepository = authUserRepository;
    }

    @Transactional
    public RefreshToken createRefreshToken(Integer userId) {
        users user = authUserRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not exist!"));

        refreshTokenRepository.deleteAllByUserId(userId);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenExpirationMs));
        refreshToken.setRevoked(false);
        return refreshTokenRepository.save(refreshToken);
    }

    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    public RefreshToken verifyExpiration(RefreshToken refreshToken){
        if (refreshToken.getExpiryDate().compareTo(Instant.now()) < 0) {
            refreshToken.setRevoked(true);
            refreshTokenRepository.save(refreshToken);
            throw new RuntimeException("Refresh token expiry!");
        }

        return refreshToken;
    }

    @Transactional
    public void revokeAllUserToken(Integer userId) {
        refreshTokenRepository.deleteAllByUserId(userId);
    }
}