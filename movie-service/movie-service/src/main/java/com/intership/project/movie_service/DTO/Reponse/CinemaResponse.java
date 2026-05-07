package com.intership.project.movie_service.DTO.Reponse;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CinemaResponse {
    Long id;
    String cinemaName;
    String address;
    Set<ScreeningRoomResponse> screeningRooms;
    boolean status; //Trạng thái đang hoạt động : 1 / ngưng hoạt động :0
}
