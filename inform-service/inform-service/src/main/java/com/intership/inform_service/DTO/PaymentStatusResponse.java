package com.intership.inform_service.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class PaymentStatusResponse {
    String emailUser;
    double priceTotal;
    Long idCreening;
    List<Seat> seat;
    boolean statusPayment;
}
