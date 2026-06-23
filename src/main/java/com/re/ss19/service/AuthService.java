package com.re.ss19.service;

import com.re.ss19.dto.*;
import com.re.ss19.entity.*;
import com.re.ss19.repository.*;
import com.re.ss19.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final FanAccountRepo fanAccountRepo;
    private final AuthSessionRepo authSessionRepo;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public LoginResponse login(LoginRequest request) {
        FanAccount fan = fanAccountRepo.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), fan.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        List<String> roles = List.of(fan.getRole()).stream()
                .collect(Collectors.toList());

        String accessToken = jwtUtil.generateAccessToken(fan.getEmail(), roles);
        String refreshToken = jwtUtil.generateRefreshToken(fan.getEmail());

        AuthSession session = new AuthSession();
        session.setAccessTokenValue(accessToken);
        session.setRefreshTokenValue(refreshToken);
        session.setIsRevoked(false);
        session.setIsExpired(false);
        session.setFan(fan);
        authSessionRepo.save(session);

        return new LoginResponse(accessToken, refreshToken);
    }

    public LoginResponse refreshToken(RefreshRequest request) {
        String refreshTokenValue = request.getRefreshToken();

        AuthSession tokenRecord = authSessionRepo.findByRefreshTokenValue(refreshTokenValue);
        if (tokenRecord == null || Boolean.TRUE.equals(tokenRecord.getIsRevoked())
                || Boolean.TRUE.equals(tokenRecord.getIsExpired())) {
            throw new RuntimeException("Refresh token is invalid");
        }

        if (jwtUtil.isTokenExpired(refreshTokenValue)) {
            tokenRecord.setIsExpired(true);
            authSessionRepo.save(tokenRecord);
            throw new RuntimeException("Refresh token has expired");
        }

        FanAccount fan = tokenRecord.getFan();

        List<String> roles = List.of(fan.getRole()).stream()
                .collect(Collectors.toList());

        String newAccessToken = jwtUtil.generateAccessToken(fan.getEmail(), roles);

        AuthSession newSession = new AuthSession();
        newSession.setAccessTokenValue(newAccessToken);
        newSession.setRefreshTokenValue(refreshTokenValue);
        newSession.setIsRevoked(false);
        newSession.setIsExpired(false);
        newSession.setFan(fan);
        authSessionRepo.save(newSession);

        return new LoginResponse(newAccessToken, refreshTokenValue);
    }

    public void logout(String email) {
        FanAccount fan = fanAccountRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Fan not found"));

        List<AuthSession> activeSessions = authSessionRepo.findAllByFanAndIsRevokedFalseAndIsExpiredFalse(fan);
        activeSessions.stream().forEach(session -> {
            session.setIsRevoked(true);
            session.setIsExpired(true);
        });
        authSessionRepo.saveAll(activeSessions);
    }
}
