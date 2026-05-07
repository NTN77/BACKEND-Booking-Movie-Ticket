package com.intership.payment_service.DTO.Response;

import com.intership.payment_service.DTO.Request.BookingRequest;
import com.intership.payment_service.DTO.Request.Seat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class PaymentResponse {
    String emailUser;
    double priceTotal;
    Long idCreening;
    List<Seat> seat;
    boolean statusPayment;
}
