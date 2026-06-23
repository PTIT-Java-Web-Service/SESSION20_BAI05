package com.re.ss19.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutResponse {
    private Long orderId;
    private Double totalAmount;
    private String qrCodeUrl;
    private String status;
    private List<CheckoutItem> items;
}
