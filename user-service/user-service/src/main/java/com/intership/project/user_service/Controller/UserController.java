package com.intership.project.user_service.Controller;

import com.intership.project.user_service.DTO.Reponse.APIResponse;
import com.intership.project.user_service.DTO.Reponse.IntrospectResponse;
import com.intership.project.user_service.DTO.Reponse.UserResponse;
import com.intership.project.user_service.DTO.Resquest.IdListRequest;
import com.intership.project.user_service.DTO.Resquest.LoginRequest;
import com.intership.project.user_service.DTO.Resquest.SignInRequest;
import com.intership.project.user_service.Error.AppException;
import com.intership.project.user_service.Model.User;
import com.intership.project.user_service.Service.AuthService;
import com.intership.project.user_service.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    AuthService authService;
    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<IntrospectResponse> introspect() {
        IntrospectResponse introspectResponse = authService.introspect();
        return ResponseEntity.ok(introspectResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<User>> userInfor(@PathVariable Long id) {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                if (response.getRoles().contains("ROLE_ADMIN")) {
                    User u = userService.findUserById(id);
                    return ResponseEntity.ok(APIResponse.<User>builder().result(u).build());
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<User>builder()
                                    .code(401)
                                    .message("unauthorized").build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<User>builder()
                                .code(401)
                                .message("unauthorized").build());
            }
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<User>builder()
                            .code(500)
                            .message("An unexpected error occurred")
                            .build());
        }
    }

    @PostMapping("/idList")
    public ResponseEntity<APIResponse<List<UserResponse>>> userResponseInfor(@RequestBody IdListRequest ids) {
        try {
            return ResponseEntity.ok(APIResponse.<List<UserResponse>>builder()
                    .result(userService.findUserResponseById(ids.getIdList()))
                    .build());
        } catch (AppException appException) {
            return ResponseEntity.status(appException.getErrorCode().getHttpStatus())
                    .body(APIResponse.<List<UserResponse>>builder()
                            .code(appException.getErrorCode().getCode())
                            .message(appException.getErrorCode().getMessage())
                            .build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<List<UserResponse>>builder()
                            .message("An unexpected error occurred")
                            .build());
        }
    }


    @PostMapping("/addUser")
    public ResponseEntity<APIResponse<UserResponse>> createUser(@RequestBody SignInRequest user) {
        try {
            UserResponse u = userService.addUser(user);
            return ResponseEntity.ok(APIResponse.<UserResponse>builder()
                    .result(u).build());
        } catch (AppException ex) {
            return ResponseEntity.status(ex.getErrorCode().getHttpStatus())
                    .body(APIResponse.<UserResponse>builder()
                            .message(ex.getErrorCode().getMessage())
                            .build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<UserResponse>builder()
                            .code(500)
                            .message("An unexpected error occurred")
                            .build());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<APIResponse<UserResponse>> login(@RequestBody LoginRequest user) {
        try {
            UserResponse u = userService.confirmLogin(user.getEmail(), user.getPassword());
            return ResponseEntity.ok(APIResponse.<UserResponse>builder()
                    .result(u).build());
        } catch (AppException ex) {
            return ResponseEntity.status(ex.getErrorCode().getHttpStatus())
                    .body(APIResponse.<UserResponse>builder()
                            .code(ex.getErrorCode().getCode())
                            .message(ex.getErrorCode().getMessage())
                            .build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<UserResponse>builder()
                            .code(500)
                            .message("An unexpected error occurred")
                            .build());
        }
    }

    @GetMapping("/getUserList")
    public ResponseEntity<APIResponse<List<User>>> userList() {
        IntrospectResponse introspect = authService.introspect();
        if (introspect.isValid()) {
            if (introspect.getRoles().contains("ROLE_ADMIN")) {
                List<User> result = userService.userList();
                return ResponseEntity.ok(APIResponse.<List<User>>builder()
                        .result(result)
                        .build());
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<List<User>>builder()
                                .code(401)
                                .message("unauthorized").build());
            }
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<List<User>>builder()
                            .code(401)
                            .message("unauthorized").build());
        }
    }

    @PostMapping("/blockUser")
    public ResponseEntity<APIResponse<Boolean>> blockUser(@RequestParam Long id) {
        IntrospectResponse introspect = authService.introspect();
        if (introspect.isValid()) {
            if (introspect.getRoles().contains("ROLE_ADMIN")) {
                boolean result = userService.blockUser(id);
                return ResponseEntity.ok(APIResponse.<Boolean>builder()
                        .result(result)
                        .build());
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<Boolean>builder()
                                .code(401)
                                .message("unauthorized").build());
            }
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<Boolean>builder()
                            .code(401)
                            .message("unauthorized").build());
        }
    }

    @PostMapping("/addRole")
    public ResponseEntity<APIResponse<UserResponse>> addRoleForUser(@RequestParam String roleName, @RequestParam Long idUser) {
        IntrospectResponse introspect = authService.introspect();
        if (introspect.isValid()) {
            if (introspect.getRoles().contains("ROLE_ADMIN")) {
                try {
                    UserResponse userResponse = userService.addRoleForUser(roleName, idUser);
                    return ResponseEntity.ok(APIResponse.<UserResponse>builder()
                            .result(userResponse)
                            .build());
                } catch (AppException e) {
                    return ResponseEntity.status(e.getErrorCode().getCode())
                            .body(APIResponse.<UserResponse>builder()
                                    .message(e.getErrorCode().getMessage()).build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<UserResponse>builder()
                                .code(401)
                                .message("unauthorized").build());
            }
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<UserResponse>builder()
                            .code(401)
                            .message("unauthorized").build());
        }
    }

}
