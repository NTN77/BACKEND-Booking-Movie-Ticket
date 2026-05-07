package com.intership.project.movie_service.DTO.Reponse;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@AllArgsConstructor
@NoArgsConstructor
@Data
@ToString
public class BookingDTO {
    private Long id;
    private Long userId;
    private Long movieId;
    private boolean status;
}
