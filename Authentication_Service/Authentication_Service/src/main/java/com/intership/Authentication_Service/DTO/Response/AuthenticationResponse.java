package com.intership.Authentication_Service.DTO.Response;

import com.intership.Authentication_Service.DTO.Request.UserRequest;
import lombok.*;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AuthenticationResponse {
    boolean authentication;
    String token;
    UserRequest userResponse;
}
