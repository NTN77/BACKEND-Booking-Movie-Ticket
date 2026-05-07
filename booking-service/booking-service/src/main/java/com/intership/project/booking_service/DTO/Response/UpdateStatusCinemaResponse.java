package com.intership.project.booking_service.DTO.Response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateStatusCinemaResponse {
    String cinemaName;
    String statusCinema;
}
