package com.intership.project.movie_service.DTO.Reponse;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RowSeatResponse {
    int id;
    String rowName;
    int seatCount;
}
