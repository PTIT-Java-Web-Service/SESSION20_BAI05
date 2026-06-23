package com.re.ss19.repository;

import com.re.ss19.entity.BookingOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingOrderRepo extends JpaRepository<BookingOrder, Long> {
}
