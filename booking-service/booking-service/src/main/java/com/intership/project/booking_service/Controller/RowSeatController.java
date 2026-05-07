package com.intership.project.booking_service.Controller;

import com.intership.project.booking_service.DTO.Response.APIResponse;
import com.intership.project.booking_service.DTO.Response.IntrospectResponse;
import com.intership.project.booking_service.Error.AppException;
import com.intership.project.booking_service.Model.RowSeat;
import com.intership.project.booking_service.Service.AuthService;
import com.intership.project.booking_service.Service.RowSeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/room/rowSeat")
public class RowSeatController {
    @Autowired
    AuthService authService;
    @Autowired
    RowSeatService rowSeatService;

    //Add RowSeat
    @PostMapping("/createSeatRow")
    public ResponseEntity<APIResponse<RowSeat>> createSeatRow(@RequestBody RowSeat rowSeat){
        try {
            IntrospectResponse introspect = authService.introspect();
            if (introspect.isValid()) {
                if (introspect.getRoles().contains("UPDATE_SYSTEM")) {
                    RowSeat movie1 = rowSeatService.addRowSeat(rowSeat);
                    return ResponseEntity.ok(APIResponse.<RowSeat>builder().result(movie1).build());
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<RowSeat>builder()
                                    .code(401)
                                    .message("UNAUTHORIZED")
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<RowSeat>builder()
                                .code(401)
                                .message("UNAUTHORIZED")
                                .build());
            }
        } catch (AppException e) {
            return ResponseEntity.status(e.getError().getCode())
                    .body(APIResponse.<RowSeat>builder()
                            .message(e.getError().getMessage())
                            .build());

        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<RowSeat>builder()
                            .code(500)
                            .message("An unexpected error occurred")
                            .build());
        }
    }
    @PutMapping("/updateRow")
    public ResponseEntity<APIResponse<Boolean>> updateRow(@RequestParam int seatCount , @RequestParam String rowName){
        try {
            IntrospectResponse introspect = authService.introspect();
            if (introspect.isValid()) {
                if (introspect.getRoles().contains("UPDATE_SYSTEM")) {
                    boolean response = rowSeatService.updateCountSeat(seatCount,rowName);
                    return ResponseEntity.ok(APIResponse.<Boolean>builder().result(response).build());
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<Boolean>builder()
                                    .code(401)
                                    .message("UNAUTHORIZED")
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<Boolean>builder()
                                .code(401)
                                .message("UNAUTHORIZED")
                                .build());
            }
        } catch (AppException e) {
            return ResponseEntity.status(e.getError().getCode())
                    .body(APIResponse.<Boolean>builder()
                            .message(e.getError().getMessage())
                            .build());

        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<Boolean>builder()
                            .code(500)
                            .message("An unexpected error occurred")
                            .build());
        }
    }
}
