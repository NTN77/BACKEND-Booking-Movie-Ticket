package com.intership.inform_service.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Time;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class CancelBooking {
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
