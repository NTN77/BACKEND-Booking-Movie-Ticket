package com.intership.project.movie_service.DTO.Reponse;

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
public class ScreeningHasIdResponse {
    private Long id;
    private Time timeStart;
    private Time timeFinish;
    private Date dateScreening;
    private String movieName;
    private Long idCinema;
    private String roomName;
    private double price;
}
