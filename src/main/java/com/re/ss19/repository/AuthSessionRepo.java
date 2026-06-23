package com.re.ss19.repository;

import com.re.ss19.entity.AuthSession;
import com.re.ss19.entity.FanAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuthSessionRepo extends JpaRepository<AuthSession, Long> {
    AuthSession findByRefreshTokenValue(String refreshTokenValue);
    AuthSession findByAccessTokenValue(String accessTokenValue);
    List<AuthSession> findAllByFanAndIsRevokedFalseAndIsExpiredFalse(FanAccount fan);
}
