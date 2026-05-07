package com.intership.project.booking_service.Model;

import jakarta.persistence.*;
import jakarta.ws.rs.DefaultValue;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Builder
@Table(name = "Booking")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String emailUser;
    private boolean status = true; // trạng thái vé (đặt hoặc hủy)
    private Long idScreening; //xuất chiếu phim
    private double priceTotal;//Tổng giá tiền của vé
    @OneToMany
    private List<Seat> seat;
    private boolean paymentStatus;
    private LocalDateTime createAt;


}
