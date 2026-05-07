package com.intership.project.movie_service.DTO.Request;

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
public class ScreeningRequest {
    private Time timeStart;
    private Time timeFinish;
    private Date dateScreening;
    private Long idCinema;
    private Long movieId;
    private String roomName;
    private double price;
}
