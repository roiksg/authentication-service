package com.example.authenticationservice.repository;

import com.example.authenticationservice.entity.RefreshToken;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    List<RefreshToken> findAllByUser_UserIdAndRevokedFalse(UUID userId);
    void deleteAllByUser_UserId(UUID userId);
}