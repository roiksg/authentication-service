package com.example.authenticationservice.security.jwt;

import com.example.authenticationservice.entity.RefreshToken;
import com.example.authenticationservice.entity.User;
import com.example.authenticationservice.repository.RefreshTokenRepository;
import com.example.authenticationservice.repository.UserRepository;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService; // переделаем чуть позже

    public RefreshToken createRefreshToken(User user) {
        refreshTokenRepository.deleteAllByUser_UserId(user.getUserId());

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(Instant.now().plus(30, ChronoUnit.DAYS));
        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken verifyAndGet(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
            .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (refreshToken.isRevoked() || refreshToken.isExpired()) {
            throw new RuntimeException("Refresh token is revoked or expired");
        }
        return refreshToken;
    }

    public void revokeToken(String token) {
        refreshTokenRepository.findByToken(token).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });
    }

    public void revokeAllUserTokens(UUID userId) {
        refreshTokenRepository.findAllByUser_UserIdAndRevokedFalse(userId)
            .forEach(rt -> rt.setRevoked(true));
        refreshTokenRepository.saveAll(
            refreshTokenRepository.findAllByUser_UserIdAndRevokedFalse(userId)
        );
    }
}