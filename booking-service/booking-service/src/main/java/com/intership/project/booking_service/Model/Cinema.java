package com.intership.project.booking_service.Model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "Cinema")
public class Cinema {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String cinemaName;
    String address;
    @ManyToMany
    Set<ScreeningRoom> screeningRooms;
    boolean status; //Trạng thái đang hoạt động : 1 / ngưng hoạt động :0
    LocalDateTime createAt;
}
