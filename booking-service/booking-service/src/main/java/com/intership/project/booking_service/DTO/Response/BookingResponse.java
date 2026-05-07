package com.intership.project.booking_service.DTO.Response;

import com.intership.project.booking_service.Model.Seat;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BookingResponse {
    Long id;
    String emailUser;
    ScreeningResponse screeningResponse;
    double priceTotal;
    List<Seat> seatList;
    boolean paymentStatus;


}
