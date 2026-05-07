package com.intership.project.booking_service.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Builder
@Table(name = "ScreeningRoom")
public class ScreeningRoom {
    @Id
    String roomName;//tên phòng chiếu
    @OneToMany
    List<RowSeat> rowSeats;//dãy ghế
}
