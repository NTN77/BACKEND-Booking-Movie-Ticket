package com.intership.project.movie_service.DTO.Reponse;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class ScreeningRoomResponse {
    String roomName;//tên phòng chiếu
    @OneToMany
    List<RowSeatResponse> rowSeats;//dãy ghế
}
