package com.re.ss19.repository;

import com.re.ss19.entity.Concert;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConcertRepo extends JpaRepository<Concert, Long> {
}
