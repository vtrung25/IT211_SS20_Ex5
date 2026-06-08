package com.example.b5.repository;

import com.example.b5.entity.AuthSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AuthSessionRepository extends JpaRepository<AuthSession, Long> {
    Optional<AuthSession> findByRefreshTokenValue(String refreshTokenValue);
    List<AuthSession> findAllByFanAccount_IdAndIsRevokedFalseAndIsExpiredFalse(Long fanId);
    boolean existsByFanAccount_EmailAndIsRevokedFalseAndIsExpiredFalse(String email);
}