package com.intership.project.user_service.Controller;

import com.intership.project.user_service.DTO.Reponse.APIResponse;
import com.intership.project.user_service.DTO.Reponse.IntrospectResponse;
import com.intership.project.user_service.DTO.Resquest.RoleRequest;
import com.intership.project.user_service.Error.AppException;
import com.intership.project.user_service.Model.Role;
import com.intership.project.user_service.Service.AuthService;
import com.intership.project.user_service.Service.RoleService;
import com.intership.project.user_service.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/role")
public class RoleController {
    @Autowired
    RoleService roleService;

    @Autowired
    AuthService authService;

    //findAll
    @GetMapping("/findAll")
    public ResponseEntity<APIResponse<List<Role>>> findAll() {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                if (response.getRoles().contains("ROLE_ADMIN")) {

                    return ResponseEntity.ok(APIResponse.<List<Role>>builder()
                            .result(roleService.getRoleList())
                            .build());
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<List<Role>>builder()
                                    .code(401)
                                    .message("UNAUTHORIZED")
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<List<Role>>builder()
                                .code(401)
                                .message("UNAUTHORIZED")
                                .build());
            }
        } catch (AppException e) {
            return ResponseEntity.status(e.getErrorCode().getCode())
                    .body(APIResponse.<List<Role>>builder()
                            .message(e.getErrorCode().getMessage())
                            .build());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<List<Role>>builder()
                            .message(ex.getMessage())
                            .build());
        }
    }

    //Tạo role
    @PostMapping("/createRole")
    public ResponseEntity<APIResponse<Role>> createRole(@RequestBody RoleRequest request) {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                if (response.getRoles().contains("ROLE_ADMIN")) {
                    Role role = roleService.addRole(request);
                    return ResponseEntity.ok(APIResponse.<Role>builder()
                            .result(role)
                            .build());
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<Role>builder()
                                    .code(401)
                                    .message("UNAUTHORIZED")
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<Role>builder()
                                .code(401)
                                .message("UNAUTHORIZED")
                                .build());
            }
        } catch (AppException e) {
            return ResponseEntity.status(e.getErrorCode().getCode())
                    .body(APIResponse.<Role>builder()
                            .message(e.getErrorCode().getMessage())
                            .build());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<Role>builder()
                            .message(ex.getMessage())
                            .build());
        }
    }

    @PutMapping("/addPermission")
    public ResponseEntity<APIResponse<Role>> addPermission(@RequestParam String roleName, @RequestParam String
            permissionName) {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                if (response.getRoles().contains("ROLE_ADMIN")) {
                    Role role = roleService.addPermission(roleName, permissionName);
                    return ResponseEntity.ok(APIResponse.<Role>builder()
                            .result(role)
                            .build());
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<Role>builder()
                                    .code(401)
                                    .message("UNAUTHORIZED")
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<Role>builder()
                                .code(401)
                                .message("UNAUTHORIZED")
                                .build());
            }
        } catch (AppException e) {
            return ResponseEntity.status(e.getErrorCode().getCode())
                    .body(APIResponse.<Role>builder()
                            .message(e.getErrorCode().getMessage())
                            .build());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<Role>builder()
                            .message(ex.getMessage())
                            .build());
        }
    }

    @PutMapping("/deletePermission")
    public ResponseEntity<APIResponse<Role>> deletePermission(@RequestParam String roleName, @RequestParam String
            permissionName) {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                if (response.getRoles().contains("ROLE_ADMIN")) {
                    Role role = roleService.deletePermission(roleName, permissionName);
                    return ResponseEntity.ok(APIResponse.<Role>builder()
                            .result(role)
                            .build());
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<Role>builder()
                                    .code(401)
                                    .message("UNAUTHORIZED")
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<Role>builder()
                                .code(401)
                                .message("UNAUTHORIZED")
                                .build());
            }
        } catch (AppException e) {
            return ResponseEntity.status(e.getErrorCode().getCode())
                    .body(APIResponse.<Role>builder()
                            .message(e.getErrorCode().getMessage())
                            .build());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<Role>builder()
                            .message(ex.getMessage())
                            .build());
        }
    }
}
