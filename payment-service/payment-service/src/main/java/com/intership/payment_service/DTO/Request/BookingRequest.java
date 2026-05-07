package com.intership.payment_service.DTO.Request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BookingRequest {
    String emailUser;
    double priceTotal;
    Long idCreening;
    List<Seat> seat;
}
