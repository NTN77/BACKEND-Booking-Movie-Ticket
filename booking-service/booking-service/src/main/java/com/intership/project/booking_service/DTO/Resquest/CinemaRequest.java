package com.intership.project.booking_service.DTO.Resquest;

import com.intership.project.booking_service.Model.ScreeningRoom;
import jakarta.persistence.ManyToMany;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CinemaRequest {
    String cinemaName;
    String address;
    Set<String> screeningRooms;
}
