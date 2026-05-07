package com.intership.project.booking_service.DTO.Response;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CheckTicketResponse {
    private Long idTicket;
    private Long idMovie;
    private String MovieName;
}
