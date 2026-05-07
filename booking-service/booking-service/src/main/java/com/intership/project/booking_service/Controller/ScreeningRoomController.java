package com.intership.project.booking_service.Controller;

import com.intership.project.booking_service.DTO.Response.APIResponse;
import com.intership.project.booking_service.DTO.Response.IntrospectResponse;
import com.intership.project.booking_service.DTO.Resquest.ScreeningRoomRequest;
import com.intership.project.booking_service.Error.AppException;
import com.intership.project.booking_service.Model.ScreeningRoom;
import com.intership.project.booking_service.Service.AuthService;
import com.intership.project.booking_service.Service.ScreenRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/screeningRoom")
public class ScreeningRoomController {
    @Autowired
    ScreenRoomService screenRoomService;
    @Autowired
    AuthService authService;

    @PostMapping("/createScreeningRoom")
    public ResponseEntity<APIResponse<ScreeningRoom>> createScreeningRoom(@RequestBody ScreeningRoomRequest request) {
        IntrospectResponse response = authService.introspect();
        if (response.isValid()) {
            if (response.getRoles().contains("UPDATE_SYSTEM")) {
                try {
                    ScreeningRoom screeningRoom = screenRoomService.createScreeningRoom(request);
                    return ResponseEntity.ok(APIResponse.<ScreeningRoom>builder()
                            .result(screeningRoom)
                            .build());
                } catch (AppException app) {
                    return ResponseEntity.status(app.getError().getStatus())
                            .body(APIResponse.<ScreeningRoom>builder()
                                    .code(app.getError().getCode())
                                    .message(app.getError().getMessage())
                                    .build());
                } catch (Exception e){
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(APIResponse.<ScreeningRoom>builder()
                                    .message(e.getMessage())
                                    .build());
                }

            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<ScreeningRoom>builder()
                                .code(401)
                                .message("401 UNAUTHORIZED")
                                .build());
            }

        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<ScreeningRoom>builder()
                            .code(401)
                            .message("401 UNAUTHORIZED")
                            .build());
        }
    }
    @GetMapping("/screeningAll")
    public List<ScreeningRoom> findAll(){
        return screenRoomService.findAll();
    }

    //Xóa seat row ra khỏi screening room
    @DeleteMapping("/deleteSeatRowInRoom")
    public ResponseEntity<APIResponse<ScreeningRoom>> deleteSeatRow(@RequestParam String roomName, @RequestParam String rowName){
        IntrospectResponse response = authService.introspect();
        if (response.isValid()) {
            if (response.getRoles().contains("UPDATE_SYSTEM")) {
                try {
                    ScreeningRoom screeningRoom = screenRoomService.deleteRowSeat(roomName,rowName);
                    return ResponseEntity.ok(APIResponse.<ScreeningRoom>builder()
                            .result(screeningRoom)
                            .build());
                } catch (AppException app) {
                    return ResponseEntity.status(app.getError().getStatus())
                            .body(APIResponse.<ScreeningRoom>builder()
                                    .code(app.getError().getCode())
                                    .message(app.getError().getMessage())
                                    .build());
                } catch (Exception e){
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(APIResponse.<ScreeningRoom>builder()
                                    .message(e.getMessage())
                                    .build());
                }

            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<ScreeningRoom>builder()
                                .code(401)
                                .message("401 UNAUTHORIZED")
                                .build());
            }

        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<ScreeningRoom>builder()
                            .code(401)
                            .message("401 UNAUTHORIZED")
                            .build());
        }
    }
    //thêm seat row ra khỏi screening room
    @PutMapping("/addSeatRowInRoom")
    public ResponseEntity<APIResponse<ScreeningRoom>> addSeatRow(@RequestParam String roomName, @RequestParam String rowName){
        IntrospectResponse response = authService.introspect();
        if (response.isValid()) {
            if (response.getRoles().contains("UPDATE_SYSTEM")) {
                try {
                    ScreeningRoom screeningRoom = screenRoomService.addRowInScreening(roomName,rowName);
                    return ResponseEntity.ok(APIResponse.<ScreeningRoom>builder()
                            .result(screeningRoom)
                            .build());
                } catch (AppException app) {
                    return ResponseEntity.status(app.getError().getStatus())
                            .body(APIResponse.<ScreeningRoom>builder()
                                    .code(app.getError().getCode())
                                    .message(app.getError().getMessage())
                                    .build());
                } catch (Exception e){
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(APIResponse.<ScreeningRoom>builder()
                                    .message(e.getMessage())
                                    .build());
                }

            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<ScreeningRoom>builder()
                                .code(401)
                                .message("401 UNAUTHORIZED")
                                .build());
            }

        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<ScreeningRoom>builder()
                            .code(401)
                            .message("401 UNAUTHORIZED")
                            .build());
        }
    }
}
