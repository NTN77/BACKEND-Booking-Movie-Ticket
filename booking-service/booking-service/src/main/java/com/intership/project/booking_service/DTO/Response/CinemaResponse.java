package com.intership.project.booking_service.DTO.Response;

import com.intership.project.booking_service.Model.ScreeningRoom;
import jakarta.persistence.ManyToMany;
import lombok.*;
import lombok.experimental.FieldDefaults;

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
    Set<ScreeningRoom> screeningRooms;
    boolean status; //Trạng thái đang hoạt động : 1 / ngưng hoạt động :0
}
