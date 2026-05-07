package com.intership.project.booking_service.DTO.Resquest;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RevenueByMovieRequest {
    List<Long> id;
    String name;
}
