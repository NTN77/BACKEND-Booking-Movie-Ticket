package com.intership.project.booking_service.Controller;

import com.intership.project.booking_service.DTO.Response.*;
import com.intership.project.booking_service.DTO.Resquest.AlterCinemaRequest;
import com.intership.project.booking_service.DTO.Resquest.CinemaRequest;
import com.intership.project.booking_service.Error.AppException;
import com.intership.project.booking_service.Model.Cinema;
import com.intership.project.booking_service.Service.AuthService;
import com.intership.project.booking_service.Service.CinemaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/Cinema")
public class CinemaController {
    @Autowired
    CinemaService cinemaService;

    @Autowired
    AuthService authService;

    @GetMapping("/cinemaListHD")
    public ResponseEntity<APIResponse<List<CinemaResponse>>> getCinemaListHD() {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                List<CinemaResponse> cinemas = cinemaService.getCinemaHD();
                return ResponseEntity.ok(APIResponse.<List<CinemaResponse>>builder()
                        .result(cinemas)
                        .build());
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<List<CinemaResponse>>builder()
                                .code(401)
                                .message("401 UNAUTHORIZED")
                                .build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<List<CinemaResponse>>builder()
                            .code(401)
                            .message("401 UNAUTHORIZED")
                            .build());
        }
    }

    @GetMapping("/cinemaAll")
    public ResponseEntity<APIResponse<List<Cinema>>> getCinemaAll() {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                if (response.getRoles().contains("ROLE_ADMIN")) {
                    List<Cinema> cinemas = cinemaService.cinemaList();
                    return ResponseEntity.ok(APIResponse.<List<Cinema>>builder()
                            .result(cinemas)
                            .build());
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<List<Cinema>>builder()
                                    .code(401)
                                    .message("401 UNAUTHORIZED 2")
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<List<Cinema>>builder()
                                .code(401)
                                .message("401 UNAUTHORIZED 3")
                                .build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<List<Cinema>>builder()
                            .code(401)
                            .message(e.getMessage())
                            .build());
        }
    }

    @GetMapping("/{id}")

    public ResponseEntity<APIResponse<CinemaResponse>> getCinemaById(@PathVariable Long id) {
        IntrospectResponse response = authService.introspect();
        if (response.isValid()) {
            try {
                CinemaResponse cinemas = cinemaService.findCinemaById(id);
                return ResponseEntity.ok(APIResponse.<CinemaResponse>builder()
                        .result(cinemas)
                        .build());
            } catch (AppException ap) {
                return ResponseEntity.status(ap.getError().getStatus())
                        .body(APIResponse.<CinemaResponse>builder()
                                .message(ap.getError().getMessage())
                                .build());
            } catch (Exception ex) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(APIResponse.<CinemaResponse>builder()
                                .message(ex.getMessage()).build());
            }
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<CinemaResponse>builder()
                            .code(401)
                            .message("401 UNAUTHORIZED 2")
                            .build());
        }
    }

    //editCinema(name,address)
    @PutMapping("/editCinema")
    public ResponseEntity<APIResponse<Cinema>> editCinema(@RequestBody AlterCinemaRequest request) {
        IntrospectResponse response = authService.introspect();
        if (response.isValid()) {
            if (response.getRoles().contains("UPDATE_SYSTEM")) {
                try {
                    Cinema cinema = cinemaService.editCinema(request);
                    return ResponseEntity.ok(APIResponse.<Cinema>builder()
                            .result(cinema)
                            .build());
                } catch (AppException e) {
                    return ResponseEntity.status(e.getError().getStatus())
                            .body(APIResponse.<Cinema>builder()
                                    .message(e.getMessage())
                                    .build());
                } catch (Exception ex) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(APIResponse.<Cinema>builder()
                                    .message(ex.getMessage())
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<Cinema>builder()
                                .code(401)
                                .message("401 UNAUTHORIZED")
                                .build());
            }
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<Cinema>builder()
                            .code(401)
                            .message("401 UNAUTHORIZED")
                            .build());
        }
    }

    //createCinema
    @PostMapping("/createCinema")
    public ResponseEntity<APIResponse<Cinema>> createCinema(@RequestBody CinemaRequest request) {
        IntrospectResponse response = authService.introspect();
        if (response.isValid()) {
            if (response.getRoles().contains("UPDATE_SYSTEM")) {
                try {
                    Cinema cinema = cinemaService.createCinema(request);
                    return ResponseEntity.ok(APIResponse.<Cinema>builder()
                            .result(cinema)
                            .build());
                } catch (AppException e) {
                    return ResponseEntity.status(e.getError().getStatus())
                            .body(APIResponse.<Cinema>builder()
                                    .message(e.getMessage())
                                    .build());
                } catch (Exception ex) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(APIResponse.<Cinema>builder()
                                    .message(ex.getMessage())
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<Cinema>builder()
                                .code(401)
                                .message("401 UNAUTHORIZED")
                                .build());
            }
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<Cinema>builder()
                            .code(401)
                            .message("401 UNAUTHORIZED")
                            .build());
        }
    }

    //Get CinemaList by idList
    @PostMapping("/getCinemaListByIdList")
    public ResponseEntity<List<CinemaResponse>> getCinemaList(@RequestBody List<Long> request) {
        List<CinemaResponse> cinemaResponses = cinemaService.findCinemaListByIdList(request);
        return ResponseEntity.ok(cinemaResponses);
    }

    //update status cinema
    @PutMapping("/updateStatus/{id}")
    public ResponseEntity<APIResponse<UpdateStatusCinemaResponse>> updateStatus(@PathVariable Long id) {
        IntrospectResponse response = authService.introspect();
        if (response.isValid()) {
            if (response.getRoles().contains("UPDATE_SYSTEM")) {
                try {
                    UpdateStatusCinemaResponse response1 = cinemaService.updateStatusCinema(id);
                    return ResponseEntity.ok(APIResponse.<UpdateStatusCinemaResponse>builder()
                            .result(response1)
                            .build());
                } catch (AppException e) {
                    return ResponseEntity.status(e.getError().getStatus())
                            .body(APIResponse.<UpdateStatusCinemaResponse>builder()
                                    .message(e.getMessage())
                                    .build());
                } catch (Exception ex) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(APIResponse.<UpdateStatusCinemaResponse>builder()
                                    .message(ex.getMessage())
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<UpdateStatusCinemaResponse>builder()
                                .code(401)
                                .message("401 UNAUTHORIZED")
                                .build());
            }
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<UpdateStatusCinemaResponse>builder()
                            .code(401)
                            .message("401 UNAUTHORIZED")
                            .build());
        }
    }
}
