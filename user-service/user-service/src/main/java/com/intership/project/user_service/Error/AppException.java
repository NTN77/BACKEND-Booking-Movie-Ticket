package com.intership.project.user_service.Error;

import lombok.*;

@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AppException extends RuntimeException{
    private ErrorCode errorCode;
}
