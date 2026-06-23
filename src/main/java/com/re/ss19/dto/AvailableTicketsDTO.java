package com.re.ss19.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailableTicketsDTO {
    private String concertName;
    private List<TicketCategoryDTO> tickets;
}
