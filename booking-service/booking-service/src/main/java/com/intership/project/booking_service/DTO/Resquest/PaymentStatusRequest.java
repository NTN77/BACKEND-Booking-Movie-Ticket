package com.intership.project.booking_service.DTO.Resquest;

import com.intership.project.booking_service.Model.Seat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class PaymentStatusRequest {
    String emailUser;
    double priceTotal;
    Long idCreening;
    List<Seat> seat;
    boolean statusPayment;
}
