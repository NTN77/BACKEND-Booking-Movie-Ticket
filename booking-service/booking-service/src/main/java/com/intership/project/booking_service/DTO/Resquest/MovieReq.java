package com.intership.project.booking_service.DTO.Resquest;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MovieReq {
    private Long id;
    private String name;
    private boolean status;
    private String description;
    private String kind;
    private int totalSeat;
    private int remainingSeat;
}
