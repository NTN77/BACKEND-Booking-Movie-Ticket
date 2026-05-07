package com.intership.project.user_service.Controller;

import com.intership.project.user_service.DTO.Reponse.APIResponse;
import com.intership.project.user_service.DTO.Reponse.IntrospectResponse;
import com.intership.project.user_service.Error.AppException;
import com.intership.project.user_service.Model.Permission;
import com.intership.project.user_service.Model.Role;
import com.intership.project.user_service.Service.AuthService;
import com.intership.project.user_service.Service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user/permission")
public class PermissionController {
    @Autowired
    PermissionService permissionService;
    @Autowired
    AuthService authService;

    @PostMapping("/createPermission")
    public ResponseEntity<APIResponse<Permission>> createPermission(@RequestBody Permission permission) {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                if (response.getRoles().contains("ROLE_ADMIN")) {
                    Permission permission1 = permissionService.addPermission(permission);
                    return ResponseEntity.ok(APIResponse.<Permission>builder()
                            .result(permission1)
                            .build());
                }else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<Permission>builder()
                                    .code(401)
                                    .message("UNAUTHORIZED")
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<Permission>builder()
                                .code(401)
                                .message("UNAUTHORIZED")
                                .build());
            }
        } catch (AppException e) {
            return ResponseEntity.status(e.getErrorCode().getCode())
                    .body(APIResponse.<Permission>builder()
                            .message(e.getErrorCode().getMessage())
                            .build());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<Permission>builder()
                            .message(ex.getMessage())
                            .build());
        }
    }

    @DeleteMapping("/deletePermission")
    public ResponseEntity<APIResponse<Void>> deletePermission(@RequestParam String permissionName) {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                if (response.getRoles().contains("ROLE_ADMIN")) {
                    permissionService.deletePermission(permissionName);
                    return ResponseEntity.ok(APIResponse.<Void>builder().build());
                }else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<Void>builder()
                                    .code(401)
                                    .message("UNAUTHORIZED")
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<Void>builder()
                                .code(401)
                                .message("UNAUTHORIZED")
                                .build());
            }
        } catch (AppException e) {
            return ResponseEntity.status(e.getErrorCode().getCode())
                    .body(APIResponse.<Void>builder()
                            .code(e.getErrorCode().getCode())
                            .message(e.getErrorCode().getMessage())
                            .build());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<Void>builder()
                            .code(ex.hashCode())
                            .message(ex.getMessage())
                            .build());
        }
    }
}
