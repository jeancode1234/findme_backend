package com.example.findme_api.repository;

import com.example.findme_api.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, String> {
    
    Optional<PasswordResetToken> findByToken(String token);
    
    Optional<PasswordResetToken> findByUserIdAndUsedAtIsNullAndExpiresAtAfter(String userId, LocalDateTime now);
    
    void deleteByExpiresAtBefore(LocalDateTime date);
}
