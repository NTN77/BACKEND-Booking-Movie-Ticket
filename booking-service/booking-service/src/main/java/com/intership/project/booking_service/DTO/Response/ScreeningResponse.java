package com.intership.project.booking_service.DTO.Response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Date;
import java.sql.Time;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ScreeningResponse {
    private Long id;
    private Time timeStart;
    private Time timeFinish;
    private Date dateScreening;
    private Long idCinema;
    private String movieName;
    private String roomName;
    private double price;


}
