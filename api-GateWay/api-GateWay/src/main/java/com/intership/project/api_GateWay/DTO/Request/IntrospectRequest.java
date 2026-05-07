package com.intership.project.api_GateWay.DTO.Request;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Getter
@Builder
public class IntrospectRequest {
    private String token;
}
