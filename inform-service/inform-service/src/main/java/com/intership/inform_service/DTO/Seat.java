package com.intership.inform_service.DTO;

import lombok.*;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
//db lưu ghế đã được đặt
public class Seat {
    int id;
    String rowName; //tên dãy ghế
    int indexSeat; // vị trí ghế
}
