package com.example.b5.service;

import com.example.b5.entity.AuthSession;
import com.example.b5.entity.FanAccount;
import com.example.b5.repository.AuthSessionRepository;
import com.example.b5.repository.FanAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final FanAccountRepository fanAccountRepository;
    private final AuthSessionRepository authSessionRepository;
    private final JwtService jwtService;

    @Transactional
    public Map<String, String> login(String email, String password) {
        FanAccount fan = fanAccountRepository.findByEmail(email)
                .filter(f -> f.getPassword().equals(password))
                .orElseThrow(() -> new RuntimeException("Email hoac mat khau khong dung"));

        String accessToken = jwtService.generateAccessToken(fan);
        String refreshToken = jwtService.generateRefreshToken(fan);

        revokeAllUserSessions(fan.getId());

        authSessionRepository.save(AuthSession.builder()
                .fanAccount(fan)
                .refreshTokenValue(refreshToken)
                .isExpired(false)
                .isRevoked(false)
                .build());

        return Map.of("accessToken", accessToken, "refreshToken", refreshToken);
    }

    @Transactional
    public Map<String, String> refresh(String refreshToken) {
        AuthSession session = authSessionRepository.findByRefreshTokenValue(refreshToken)
                .orElseThrow(() -> new RuntimeException("Refresh Token khong ton tai"));

        if (session.isRevoked() || session.isExpired()) {
            throw new RuntimeException("Refresh Token da bi thu hoi hoac het han");
        }

        String newAccessToken = jwtService.generateAccessToken(session.getFanAccount());
        return Map.of("accessToken", newAccessToken);
    }

    @Transactional
    public void logout(String email) {
        FanAccount fan = fanAccountRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Fan khong ton tai"));
        revokeAllUserSessions(fan.getId());
    }

    private void revokeAllUserSessions(Long fanId) {
        List<AuthSession> activeSessions = authSessionRepository.findAllByFanAccount_IdAndIsRevokedFalseAndIsExpiredFalse(fanId);
        if (activeSessions.isEmpty()) return;

        List<AuthSession> revokedSessions = activeSessions.stream()
                .peek(session -> {
                    session.setExpired(true);
                    session.setRevoked(true);
                })
                .collect(Collectors.toList());

        authSessionRepository.saveAll(revokedSessions);
    }
}