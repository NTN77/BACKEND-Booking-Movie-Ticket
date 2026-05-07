package com.intership.project.movie_service.DTO.Reponse;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RevenueByMovieResponse {
    List<Long> id;
    String name;
}
