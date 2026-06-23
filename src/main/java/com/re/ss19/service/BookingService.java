package com.re.ss19.service;

import com.re.ss19.client.QrGeneratorClient;
import com.re.ss19.dto.*;
import com.re.ss19.entity.*;
import com.re.ss19.repository.*;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final FanAccountRepo fanAccountRepo;
    private final TicketCategoryRepo ticketCategoryRepo;
    private final BookingOrderRepo bookingOrderRepo;
    private final BookingItemRepo bookingItemRepo;
    private final QrGeneratorClient qrGeneratorClient;

    public Map<String, List<AvailableTicketsDTO>> getAvailableTickets() {
        List<TicketCategory> allTickets = ticketCategoryRepo.findAll();

        Map<String, List<TicketCategoryDTO>> groupedByConcert = allTickets.stream()
                .filter(tc -> tc.getRemainingQuantity() > 0)
                .collect(Collectors.groupingBy(
                        tc -> tc.getConcert().getName(),
                        Collectors.mapping(tc -> {
                            TicketCategoryDTO dto = new TicketCategoryDTO();
                            dto.setId(tc.getId());
                            dto.setName(tc.getName());
                            dto.setPrice(tc.getPrice());
                            dto.setRemainingQuantity(tc.getRemainingQuantity());
                            return dto;
                        }, Collectors.toList())
                ));

        Map<String, List<AvailableTicketsDTO>> result = new LinkedHashMap<>();
        groupedByConcert.forEach((concertName, tickets) -> {
            result.put(concertName, List.of(new AvailableTicketsDTO(concertName, tickets)));
        });

        return result;
    }

    public CheckoutResponse checkout(String email, CheckoutRequest request) {
        FanAccount fan = fanAccountRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Fan not found"));

        List<TicketCategory> ticketCategories = request.getItems().stream()
                .map(item -> {
                    TicketCategory tc = ticketCategoryRepo.findById(item.getTicketCategoryId())
                            .orElseThrow(() -> new RuntimeException("Ticket category not found"));
                    if (tc.getRemainingQuantity() < item.getQuantity()) {
                        throw new RuntimeException("Not enough tickets for category: " + tc.getName());
                    }
                    tc.setRemainingQuantity(tc.getRemainingQuantity() - item.getQuantity());
                    return tc;
                })
                .collect(Collectors.toList());

        ticketCategoryRepo.saveAll(ticketCategories);

        double totalAmount = request.getItems().stream()
                .mapToDouble(item -> {
                    TicketCategory tc = ticketCategoryRepo.findById(item.getTicketCategoryId()).get();
                    return item.getQuantity() * tc.getPrice();
                })
                .sum();

        BookingOrder order = new BookingOrder();
        order.setFan(fan);
        order.setTotalAmount(totalAmount);
        order.setStatus("PENDING_QR");
        order = bookingOrderRepo.save(order);

        final BookingOrder finalOrder = order;
        List<BookingItem> bookingItems = request.getItems().stream()
                .map(item -> {
                    TicketCategory tc = ticketCategoryRepo.findById(item.getTicketCategoryId()).get();
                    BookingItem bi = new BookingItem();
                    bi.setOrder(finalOrder);
                    bi.setTicketCategory(tc);
                    bi.setQuantity(item.getQuantity());
                    bi.setSubTotal(item.getQuantity() * tc.getPrice());
                    return bi;
                })
                .collect(Collectors.toList());

        bookingItemRepo.saveAll(bookingItems);

        String qrCodeUrl;
        String status;
        try {
            qrCodeUrl = qrGeneratorClient.generateQr(order.getId(), fan.getEmail());
            status = "SUCCESS";
        } catch (FeignException e) {
            qrCodeUrl = null;
            status = "PENDING_QR";
        }

        order.setQrCodeUrl(qrCodeUrl);
        order.setStatus(status);
        bookingOrderRepo.save(order);

        CheckoutResponse response = new CheckoutResponse();
        response.setOrderId(order.getId());
        response.setTotalAmount(order.getTotalAmount());
        response.setQrCodeUrl(order.getQrCodeUrl());
        response.setStatus(order.getStatus());
        response.setItems(request.getItems());
        return response;
    }
}
