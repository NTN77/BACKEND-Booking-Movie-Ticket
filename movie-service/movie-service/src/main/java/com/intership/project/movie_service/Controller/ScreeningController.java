package com.intership.project.movie_service.Controller;

import com.intership.project.movie_service.DTO.Reponse.*;
import com.intership.project.movie_service.DTO.Request.DateRequest;
import com.intership.project.movie_service.DTO.Request.EditScreeningRequest;
import com.intership.project.movie_service.DTO.Request.ScreeningRequest;
import com.intership.project.movie_service.Error.AppException;
import com.intership.project.movie_service.Service.AuthService;
import com.intership.project.movie_service.Service.ScreeningService;
import com.intership.project.movie_service.model.Screening;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/movie/Screening")
public class ScreeningController {
    @Autowired
    ScreeningService screeningService;
    @Autowired
    AuthService authService;

    @PostMapping("/getScreening")
    public ResponseEntity<APIResponse<ScreeningHasIdResponse>> getScreening(@RequestParam Long idScreening) {
        try {
            ScreeningHasIdResponse screening1 = screeningService.getScreeingById(idScreening);
            return ResponseEntity.ok(APIResponse.<ScreeningHasIdResponse>builder().result(screening1).build());
        } catch (AppException appException) {
            return ResponseEntity.status(appException.getError().getCode())
                    .body(APIResponse.<ScreeningHasIdResponse>builder()
                            .code(appException.getError().getCode())
                            .message(appException.getError().getMessage())
                            .build());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<ScreeningHasIdResponse>builder()
                            .code(500)
                            .message("An unexpected error occurred")
                            .build());
        }
    }

    @PostMapping("/addScreening")
    public ResponseEntity<APIResponse<ScreeningResponse>> addScreening(@RequestBody ScreeningRequest screening) {
        try {
            IntrospectResponse introspectResponse = authService.introspect();
            if (introspectResponse.isValid()) {
                if (introspectResponse.getRoles().contains("ROLE_ADMIN")) {
                    try {
                        APIResponse<ScreeningResponse> screening1 = screeningService.addScreening(screening);
                        return ResponseEntity.ok(screening1);
                    } catch (AppException appException) {
                        return ResponseEntity.status(appException.getError().getCode())
                                .body(APIResponse.<ScreeningResponse>builder()
                                        .code(appException.getError().getCode())
                                        .message(appException.getError().getMessage())
                                        .build());
                    } catch (Exception ex) {
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(APIResponse.<ScreeningResponse>builder()
                                        .code(500)
                                        .message("An unexpected error occurred")
                                        .build());
                    }
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<ScreeningResponse>builder()
                                    .message("USER NOT ROLE!").build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<ScreeningResponse>builder()
                                .message("401 UNAUTHORIZED").build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<ScreeningResponse>builder()
                            .message("401 UNAUTHORIZED").build());
        }
    }


    // find all screening by time
    @PostMapping("/allScreeningByDate")
    public ResponseEntity<APIResponse<List<ScreeningResponse>>> allScreeningByDate(@RequestBody DateRequest date) {
        try {
            IntrospectResponse introspectResponse = authService.introspect();
            if (introspectResponse.isValid()) {
                if (introspectResponse.getRoles().contains("ROLE_USER")) {
                    try {
                        List<ScreeningResponse> responses = screeningService.screeningListByDate(date.getDate());
                        return ResponseEntity.ok(APIResponse.<List<ScreeningResponse>>builder().result(responses).build());
                    } catch (AppException appException) {
                        return ResponseEntity.status(appException.getError().getCode())
                                .body(APIResponse.<List<ScreeningResponse>>builder()
                                        .code(appException.getError().getCode())
                                        .message(appException.getError().getMessage())
                                        .build());
                    } catch (Exception ex) {
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(APIResponse.<List<ScreeningResponse>>builder()
                                        .code(500)
                                        .message("An unexpected error occurred")
                                        .build());
                    }
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<List<ScreeningResponse>>builder()
                                    .message("USER NOT ROLE!").build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<List<ScreeningResponse>>builder()
                                .message("401 UNAUTHORIZED").build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<List<ScreeningResponse>>builder()
                            .message("401 UNAUTHORIZED").build());
        }
    }

    // find all screening
    @GetMapping("/allScreening")
    public ResponseEntity<APIResponse<List<Screening>>> allScreening() {
        try {
            IntrospectResponse introspectResponse = authService.introspect();
            if (introspectResponse.isValid()) {
                if (introspectResponse.getRoles().contains("ROLE_USER")) {
                    try {
                        List<Screening> responses = screeningService.screeningList();   
                        return ResponseEntity.ok(APIResponse.<List<Screening>>builder().result(responses).build());
                    } catch (AppException appException) {
                        return ResponseEntity.status(appException.getError().getCode())
                                .body(APIResponse.<List<Screening>>builder()
                                        .code(appException.getError().getCode())
                                        .message(appException.getError().getMessage())
                                        .build());
                    } catch (Exception ex) {
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(APIResponse.<List<Screening>>builder()
                                        .code(500)
                                        .message("An unexpected error occurred")
                                        .build());
                    }
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<List<Screening>>builder()
                                    .message("USER NOT ROLE!").build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<List<Screening>>builder()
                                .message("401 UNAUTHORIZED").build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<List<Screening>>builder()
                            .message("401 UNAUTHORIZED").build());
        }
    }

    // find all screening By IdMovie
    @PostMapping("/allScreeningByMovieId")
    public ResponseEntity<APIResponse<List<ScreeningResponse>>> allScreeningByMovieId(@RequestParam Long idMovie) {
        try {
            IntrospectResponse introspectResponse = authService.introspect();
            if (introspectResponse.isValid()) {
                if (introspectResponse.getRoles().contains("ROLE_USER")) {
                    try {
                        List<ScreeningResponse> responses = screeningService.screeningListByIdMovie(idMovie);
                        return ResponseEntity.ok(APIResponse.<List<ScreeningResponse>>builder().result(responses).build());
                    } catch (AppException appException) {
                        return ResponseEntity.status(appException.getError().getCode())
                                .body(APIResponse.<List<ScreeningResponse>>builder()
                                        .code(appException.getError().getCode())
                                        .message(appException.getError().getMessage())
                                        .build());
                    } catch (Exception ex) {
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(APIResponse.<List<ScreeningResponse>>builder()
                                        .code(500)
                                        .message(ex.getMessage())
                                        .build());
                    }
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<List<ScreeningResponse>>builder()
                                    .message("USER NOT ROLE!").build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<List<ScreeningResponse>>builder()
                                .message("401 UNAUTHORIZED").build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<List<ScreeningResponse>>builder()
                            .message("401 UNAUTHORIZED").build());
        }
    }


    //1B3)find all screening by idCinema
    @GetMapping("/findScreening/idCinema/{idCinema}")
    public ResponseEntity<APIResponse<List<ScreeningResponse>>> findScreeningByIdCinema(@PathVariable Long idCinema) {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                try {
                    List<ScreeningResponse> screeningResponse = screeningService.getScreeningByIdCinema(idCinema);
                    return ResponseEntity.ok(APIResponse.<List<ScreeningResponse>>builder()
                            .result(screeningResponse)
                            .build());
                } catch (AppException a) {
                    return ResponseEntity.status(a.getError().getCode())
                            .body(APIResponse.<List<ScreeningResponse>>builder()
                                    .message(a.getError().getMessage())
                                    .build());
                } catch (Exception e) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(APIResponse.<List<ScreeningResponse>>builder()
                                    .message(e.getMessage())
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<List<ScreeningResponse>>builder()
                                .message("401 UNAUTHORIZED").build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<List<ScreeningResponse>>builder()
                            .message("401 UNAUTHORIZED").build());
        }
    }


    // delete screening
    @DeleteMapping("/deleteScreening")
    public ResponseEntity<APIResponse<Boolean>> deleteScreening(@RequestParam Long idScreening) {
        try {
            IntrospectResponse introspectResponse = authService.introspect();
            if (introspectResponse.isValid()) {
                if (introspectResponse.getRoles().contains("ROLE_ADMIN")) {
                    try {
                        boolean responses = screeningService.deleteScreening(idScreening);
                        return ResponseEntity.ok(APIResponse.<Boolean>builder().result(responses).build());
                    } catch (AppException appException) {
                        return ResponseEntity.status(appException.getError().getCode())
                                .body(APIResponse.<Boolean>builder()
                                        .code(appException.getError().getCode())
                                        .message(appException.getError().getMessage())
                                        .build());
                    } catch (Exception ex) {
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(APIResponse.<Boolean>builder()
                                        .code(500)
                                        .message("An unexpected error occurred")
                                        .build());
                    }
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<Boolean>builder()
                                    .message("USER NOT ROLE!").build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<Boolean>builder()
                                .message("401 UNAUTHORIZED").build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<Boolean>builder()
                            .message("401 UNAUTHORIZED").build());
        }
    }

    @PutMapping("/editScreening")
    public ResponseEntity<APIResponse<ScreeningResponse>> editScreening(@RequestBody EditScreeningRequest request) {
        try {
            IntrospectResponse introspectResponse = authService.introspect();
            if (introspectResponse.isValid()) {
                if (introspectResponse.getRoles().contains("ROLE_ADMIN")) {
                    try {
                        ScreeningResponse screeningResponse = screeningService.alterScreening(request);
                        return ResponseEntity.ok(APIResponse.<ScreeningResponse>builder().result(screeningResponse).build());
                    } catch (AppException appException) {
                        return ResponseEntity.status(appException.getError().getCode())
                                .body(APIResponse.<ScreeningResponse>builder()
                                        .code(appException.getError().getCode())
                                        .message(appException.getError().getMessage())
                                        .build());
                    } catch (Exception ex) {
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(APIResponse.<ScreeningResponse>builder()
                                        .code(500)
                                        .message("An unexpected error occurred")
                                        .build());
                    }
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<ScreeningResponse>builder()
                                    .message("USER NOT ROLE!").build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<ScreeningResponse>builder()
                                .message("401 UNAUTHORIZED").build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<ScreeningResponse>builder()
                            .message("401 UNAUTHORIZED").build());
        }

    }
    @GetMapping("/getIdScreeningByIdMovie/{idMovie}")
    public ResponseEntity<APIResponse<RevenueByMovieResponse>> getIdScreeningByIdMovie(@PathVariable Long idMovie){
        return ResponseEntity.ok(APIResponse.<RevenueByMovieResponse>builder()
                        .result(screeningService.idScreeningByIdMovie(idMovie))
                .build());
    }
    @GetMapping("/getIdScreeningByIdCinema/{idCinema}")
    public ResponseEntity<APIResponse<List<Long>>> getIdScreeningByIdCinema(@PathVariable Long idCinema){
        return ResponseEntity.ok(APIResponse.<List<Long>>builder()
                .result(screeningService.idScreeningByIdCinema(idCinema))
                .build());
    }


}
