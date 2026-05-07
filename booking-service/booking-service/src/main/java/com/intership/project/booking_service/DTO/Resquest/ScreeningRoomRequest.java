package com.intership.project.booking_service.DTO.Resquest;

import com.intership.project.booking_service.Model.RowSeat;
import jakarta.persistence.OneToMany;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ScreeningRoomRequest {
    String roomName;//tên phòng chiếu
    List<String> rowSeats;//dãy ghế
}
