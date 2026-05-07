package com.intership.project.booking_service.Model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Builder
@Table(name = "Seat")
@FieldDefaults(level = AccessLevel.PRIVATE)
//db lưu ghế đã được đặt
public class Seat  {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;
    String rowName; //tên dãy ghế
    int indexSeat; // vị trí ghế
}
