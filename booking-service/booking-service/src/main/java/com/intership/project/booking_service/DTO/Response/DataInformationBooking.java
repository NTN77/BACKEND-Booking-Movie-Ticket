package com.intership.project.booking_service.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;
import java.sql.Time;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class DataInformationBooking {
    String userEmail;
    Long idBooking;
    Time timeStart;
    Time timeFinish;
    Date dateScreening;
    String movieName;
    String roomName;
    String seats;
    String cinemaName;
    String address;
}
