package com.intership.project.movie_service.DTO.Reponse;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.sql.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MovieResponse implements Serializable {
    private Long id;
    private String name;
    private boolean status;
    private String description;
    private String kind;
    private Date releaseDate;

}
