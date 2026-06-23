package com.re.ss19.repository;

import com.re.ss19.entity.FanAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FanAccountRepo extends JpaRepository<FanAccount, Long> {
    Optional<FanAccount> findByEmail(String email);
}
