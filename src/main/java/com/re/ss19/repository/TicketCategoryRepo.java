package com.re.ss19.repository;

import com.re.ss19.entity.TicketCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketCategoryRepo extends JpaRepository<TicketCategory, Long> {
}
