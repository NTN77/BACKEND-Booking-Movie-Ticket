package com.intership.project.booking_service.Model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "RowSeat")
public class RowSeat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;
    String rowName;
    int seatCount;
}
