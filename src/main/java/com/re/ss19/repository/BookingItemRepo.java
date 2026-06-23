package com.re.ss19.repository;

import com.re.ss19.entity.BookingItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingItemRepo extends JpaRepository<BookingItem, Long> {
}
