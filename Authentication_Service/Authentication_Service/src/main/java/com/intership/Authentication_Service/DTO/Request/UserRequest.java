package com.intership.Authentication_Service.DTO.Request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UserRequest {
        private long id;
        private String name;
        private String email;
        private String role;
}
