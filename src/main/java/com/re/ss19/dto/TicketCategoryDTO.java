package com.re.ss19.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketCategoryDTO {
    private Long id;
    private String name;
    private Double price;
    private Integer remainingQuantity;
}
