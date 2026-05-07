package com.intership.project.booking_service.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class APIResponse<T> {
    @Builder.Default
    private int code = 200;
    private String message;
    private T result;
}
