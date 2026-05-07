package com.intership.project.user_service.Error;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public enum ErrorCode {
    //User
    UNAUTHENTICATED(401,"Unauthentication!", HttpStatus.UNAUTHORIZED),

    EMAIL_EXIST(800,"Email exist!",HttpStatus.EXPECTATION_FAILED),
    EMAIL_NOT_EXIST(801,"Email not exist!", HttpStatus.EXPECTATION_FAILED),
    NAME_EXIST(802,"Name exist!", HttpStatus.EXPECTATION_FAILED),
    PASSWORD_NOT_CORRECT(803,"Password not correct!", HttpStatus.EXPECTATION_FAILED),

    USER_NOT_EXIST(900,"User not exist!",HttpStatus.NOT_FOUND),
    USER_CONTAINER_ROLE(901,"User container role!", HttpStatus.EXPECTATION_FAILED),
    USER_NOT_CONTAINER_ROLE(901,"User not container role!", HttpStatus.EXPECTATION_FAILED),
    USER_REMOVE_ROLE_FAILED(902,"User remove role failed!", HttpStatus.EXPECTATION_FAILED),
    BLOCK_USER(903,"User have been block!",HttpStatus.NOT_FOUND),





    ROLE_NOT_EXIST(920,"Role not exist!", HttpStatus.EXPECTATION_FAILED),
    ROLE_EXIST(921,"Role exist!", HttpStatus.EXPECTATION_FAILED),
    ROLE_NOT_CONTAINER_PERMISSION(922,"Role not container permission!", HttpStatus.EXPECTATION_FAILED),
    ROLE_REMOVE_PERMISSON_FAILED(922,"Role remove permission failed!", HttpStatus.EXPECTATION_FAILED),



    PERMISSION_EXIST(930,"Permission exist!", HttpStatus.EXPECTATION_FAILED),
    PERMISSION_NOT_EXIST(931,"Permission not exist!", HttpStatus.EXPECTATION_FAILED),

    ;

    int code;
    String message;
    HttpStatus httpStatus;


}
