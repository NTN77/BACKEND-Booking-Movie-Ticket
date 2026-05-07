package com.intership.project.movie_service.DTO.Request;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FindScreeningRequest {
    private Date date;
    private Long idMovie;
    private Long idCinema;

}
