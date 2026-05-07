package com.intership.project.movie_service.DTO.Request;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EditScreeningRequest implements Serializable {
    Long idScreening;
    String roomScreening;
    Time timeStart;
    Time timeFinish;
    Date dateScreening;
    double price;
}
