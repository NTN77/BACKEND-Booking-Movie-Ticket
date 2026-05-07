package com.intership.project.booking_service.DTO.Response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SeatEmptyResponse {
    String roomName;
    List<RowSeatResponse> rowSeat;//ds dãy ghế
}
