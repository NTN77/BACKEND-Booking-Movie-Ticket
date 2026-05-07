package com.intership.project.booking_service.DTO.Resquest;

import com.intership.project.booking_service.Model.Seat;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BookingRequest {
     String emailUser;
     Long idScreening;
     List<Seat> indexSeatList;

}
