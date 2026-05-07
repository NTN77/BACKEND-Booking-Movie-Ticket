package com.intership.project.booking_service.DTO.Resquest;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Date;
import java.sql.Time;
import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CancelBookingRequest {
    String userEmail;
    Long idBooking;
    Time timeStart;
    Time timeFinish;
    Date dateScreening;
    String movieName;
    String roomName;
    String seats;
}
