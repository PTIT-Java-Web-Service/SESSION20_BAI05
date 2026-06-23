package com.re.ss19.controller;

import com.re.ss19.dto.AvailableTicketsDTO;
import com.re.ss19.dto.CheckoutRequest;
import com.re.ss19.dto.CheckoutResponse;
import com.re.ss19.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/concert")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @GetMapping("/tickets/available")
    public ResponseEntity<Map<String, List<AvailableTicketsDTO>>> getAvailableTickets() {
        return ResponseEntity.ok(bookingService.getAvailableTickets());
    }

    @PostMapping("/bookings/checkout")
    public ResponseEntity<CheckoutResponse> checkout(@RequestBody CheckoutRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(bookingService.checkout(email, request));
    }
}
