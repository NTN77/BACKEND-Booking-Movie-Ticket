package com.intership.project.booking_service.DTO.Response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RowSeatResponse {
     String rowName;
     List<Integer> index;


}
