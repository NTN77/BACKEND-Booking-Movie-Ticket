package com.intership.chatAdmin_service.Controller;

import com.intership.chatAdmin_service.DTO.Response.APIResponse;
import com.intership.chatAdmin_service.DTO.Response.IntrospectResponse;
import com.intership.chatAdmin_service.DTO.Response.MessageResponse;
import com.intership.chatAdmin_service.DTO.Response.UserResponse;
import com.intership.chatAdmin_service.Model.Message;
import com.intership.chatAdmin_service.Service.AuthService;
import com.intership.chatAdmin_service.Service.ChatAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/message")
public class MessageController {
    @Autowired
    ChatAdminService chatAdminService;

    @Autowired
    AuthService authService;

    //select list user send message to admin
    @GetMapping("/userSends")
    public ResponseEntity<APIResponse<List<UserResponse>>> listUserSend(@RequestParam Long idAdmin) {
        try {
            IntrospectResponse introspectResponse = authService.introspect();
            if (introspectResponse.isValid()) {
                if (introspectResponse.getRoles().contains("ROLE_ADMIN")) {
                    List<UserResponse> userResponses = chatAdminService.userSendMessage(idAdmin);
                    return ResponseEntity.ok(APIResponse.<List<UserResponse>>builder()
                            .result(userResponses)
                            .build());
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<List<UserResponse>>builder()
                                    .message("401 UNAUTHORIZED")
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<List<UserResponse>>builder()
                                .message("401 UNAUTHORIZED")
                                .build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<List<UserResponse>>builder()
                            .message(e.getMessage())
                            .build());
        }
    }

    @GetMapping("/messageHistory")
    public ResponseEntity<APIResponse<List<MessageResponse>>> messageHistory(@RequestParam Long idUserSend, @RequestParam Long idUserTo) {
        try {
            IntrospectResponse introspectResponse = authService.introspect();
            if (introspectResponse.isValid()) {
                List<MessageResponse> userResponses = chatAdminService.messageHistory(idUserSend,idUserTo);
                return ResponseEntity.ok(APIResponse.<List<MessageResponse>>builder()
                        .result(userResponses)
                        .build());
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<List<MessageResponse>>builder()
                                .message("401 UNAUTHORIZED")
                                .build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<List<MessageResponse>>builder()
                            .message(e.getMessage())
                            .build());
        }
    }
}
