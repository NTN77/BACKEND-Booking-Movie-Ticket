package com.intership.project.booking_service.Controller;

import com.intership.project.booking_service.DTO.Response.*;
import com.intership.project.booking_service.DTO.Resquest.BookingRequest;
import com.intership.project.booking_service.Error.AppException;

import com.intership.project.booking_service.Model.Booking;
import com.intership.project.booking_service.Service.AuthService;
import com.intership.project.booking_service.Service.BookingRabbitMQ;
import com.intership.project.booking_service.Service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/booking")
public class BookingController {


    @Autowired
    private BookingService bookingService;
    @Autowired
    private BookingRabbitMQ bookingRabbitMQ;

    @Autowired
    private AuthService authService;

    //introspect token
    @GetMapping
    public ResponseEntity<IntrospectResponse> introspect() {
        IntrospectResponse introspectResponse = authService.introspect();
        return ResponseEntity.ok(introspectResponse);
    }

    //Lấy ra ds ghế trống theo xuất chiếu
    @PostMapping("/seatEmptyByScreening")
    public ResponseEntity<APIResponse<SeatEmptyResponse>> getSeatEmptyByScreening(@RequestParam Long idScreening) {
        IntrospectResponse response = authService.introspect();
        if (response.isValid()) {
            if (response.getRoles().contains("ROLE_USER")) {
                try {
                    SeatEmptyResponse seatEmptyResponse = bookingService.seatEmptyInRoom(idScreening);
                    return ResponseEntity.ok(APIResponse.<SeatEmptyResponse>builder()
                            .result(seatEmptyResponse)
                            .build());
                } catch (AppException app) {
                    return ResponseEntity.status(app.getError().getStatus())
                            .body(APIResponse.<SeatEmptyResponse>builder()
                                    .code(app.getError().getCode())
                                    .message(app.getError().getMessage())
                                    .build());
                } catch (Exception e) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(APIResponse.<SeatEmptyResponse>builder()
                                    .message(e.getMessage())
                                    .build());
                }

            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<SeatEmptyResponse>builder()
                                .code(401)
                                .message("401 UNAUTHORIZED")
                                .build());
            }

        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<SeatEmptyResponse>builder()
                            .code(401)
                            .message("401 UNAUTHORIZED")
                            .build());
        }
    }

    //Tạo booking
    @PostMapping("/createTicket")
    public ResponseEntity<APIResponse<BookingResponse>> createTicket(@RequestBody BookingRequest request) {
        IntrospectResponse response = authService.introspect();
        if (response.isValid()) {
            if (response.getRoles().contains("BOOKING_TICKET")) {
                try {
                    BookingResponse bookingResponse = bookingService.createTicket(request);
                    return ResponseEntity.ok(APIResponse.<BookingResponse>builder()
                            .result(bookingResponse)
                            .build());
                } catch (AppException app) {
                    return ResponseEntity.status(app.getError().getStatus())
                            .body(APIResponse.<BookingResponse>builder()
                                    .code(app.getError().getCode())
                                    .message(app.getError().getMessage())
                                    .build());
                } catch (Exception e) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(APIResponse.<BookingResponse>builder()
                                    .message(e.getMessage())
                                    .build());
                }

            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<BookingResponse>builder()
                                .code(401)
                                .message("401 UNAUTHORIZED")
                                .build());
            }

        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<BookingResponse>builder()
                            .code(401)
                            .message("401 UNAUTHORIZED")
                            .build());
        }
    }

    //Hủy booking
    @PutMapping("/cancelBooking")
    public ResponseEntity<APIResponse<Boolean>> cancelBooking(@RequestParam Long idBooking) {
        IntrospectResponse response = authService.introspect();
        if (response.isValid()) {
            if (response.getRoles().contains("ROLE_USER")) {
                try {
                    boolean cancelTicket = bookingService.cancelTicket(idBooking);
                    return ResponseEntity.ok(APIResponse.<Boolean>builder()
                            .result(cancelTicket)
                            .build());
                } catch (AppException app) {
                    return ResponseEntity.status(app.getError().getStatus())
                            .body(APIResponse.<Boolean>builder()
                                    .code(app.getError().getCode())
                                    .message(app.getError().getMessage())
                                    .build());
                } catch (Exception e) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(APIResponse.<Boolean>builder()
                                    .message(e.getMessage())
                                    .build());
                }

            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<Boolean>builder()
                                .code(401)
                                .message("401 UNAUTHORIZED")
                                .build());
            }

        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<Boolean>builder()
                            .code(401)
                            .message("401 UNAUTHORIZED")
                            .build());
        }
    }


    //GetBooking theo userEmail
    @GetMapping("/bookingList/{emailUser}")
    public ResponseEntity<APIResponse<List<BookingResponse>>> getBookingByEmailUser(@PathVariable String emailUser) {
        IntrospectResponse response = authService.introspect();
        if (response.isValid()) {
            if (response.getRoles().contains("ROLE_USER")) {
                try {
                    List<BookingResponse> responses = bookingService.getBookingByEmailUser(emailUser);
                    return ResponseEntity.ok(APIResponse.<List<BookingResponse>>builder()
                            .result(responses)
                            .build());
                } catch (AppException app) {
                    return ResponseEntity.status(app.getError().getStatus())
                            .body(APIResponse.<List<BookingResponse>>builder()
                                    .code(app.getError().getCode())
                                    .message(app.getError().getMessage())
                                    .build());
                } catch (Exception e) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(APIResponse.<List<BookingResponse>>builder()
                                    .message(e.getMessage())
                                    .build());
                }

            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<List<BookingResponse>>builder()
                                .code(401)
                                .message("401 UNAUTHORIZED")
                                .build());
            }

        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<List<BookingResponse>>builder()
                            .code(401)
                            .message("401 UNAUTHORIZED")
                            .build());
        }
    }

    //GetCancelBooking theo userEmail
    @GetMapping("/cancelBookingList/{emailUser}")
    public ResponseEntity<APIResponse<List<BookingResponse>>> getCancelBookingByEmailUser(@PathVariable String emailUser) {
        IntrospectResponse response = authService.introspect();
        if (response.isValid()) {
            if (response.getRoles().contains("ROLE_USER")) {
                try {
                    List<BookingResponse> responses = bookingService.getCancelBookingByEmailUser(emailUser);
                    return ResponseEntity.ok(APIResponse.<List<BookingResponse>>builder()
                            .result(responses)
                            .build());
                } catch (AppException app) {
                    return ResponseEntity.status(app.getError().getStatus())
                            .body(APIResponse.<List<BookingResponse>>builder()
                                    .code(app.getError().getCode())
                                    .message(app.getError().getMessage())
                                    .build());
                } catch (Exception e) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(APIResponse.<List<BookingResponse>>builder()
                                    .message(e.getMessage())
                                    .build());
                }

            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<List<BookingResponse>>builder()
                                .code(401)
                                .message("401 UNAUTHORIZED")
                                .build());
            }

        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<List<BookingResponse>>builder()
                            .code(401)
                            .message("401 UNAUTHORIZED")
                            .build());
        }
    }

    //Quản lý booking dành cho admin
    @GetMapping("/bookingAll")
    public ResponseEntity<APIResponse<List<Booking>>> getBookingALl() {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                if (response.getRoles().contains("ROLE_ADMIN")) {
                    List<Booking> bookings = bookingService.bookingAll();
                    return ResponseEntity.ok(APIResponse.<List<Booking>>builder()
                            .result(bookings)
                            .build());
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<List<Booking>>builder()
                                    .code(401)
                                    .message("NO ROLE!")
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<List<Booking>>builder()
                                .code(401)
                                .message("401 UNAUTHORIZED")
                                .build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<List<Booking>>builder()
                            .code(401)
                            .message("401 UNAUTHORIZED")
                            .build());
        }
    }

    //Thống kê doanh thu theo Phim
    @GetMapping("/revenueTotalByMovie")
    public ResponseEntity<APIResponse<RevenueResponse>> revenueTotalByMovie(@RequestParam Long idMovie) {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                if (response.getRoles().contains("ROLE_ADMIN")) {
                   try {
                       return ResponseEntity.ok(APIResponse.<RevenueResponse>builder()
                               .result(bookingService.revenueTotalByMovie(idMovie))
                               .build());
                   }catch (AppException a){
                       return ResponseEntity.status(a.getError().getStatus())
                               .body(APIResponse.<RevenueResponse>builder()
                                       .code(a.getError().getCode())
                                       .message(a.getError().getMessage())
                                       .build());
                   }
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<RevenueResponse>builder()
                                    .code(401)
                                    .message("401 UNAUTHORIZED 5")
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<RevenueResponse>builder()
                                .code(401)
                                .message("401 UNAUTHORIZED 3")
                                .build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<RevenueResponse>builder()
                            .code(401)
                            .message(e.getMessage())
                            .build());
        }
    }

    //Thống kê doanh thu theo rạp
    @GetMapping("/revenueTotalByCinema")
    public ResponseEntity<APIResponse<RevenueResponse>> revenueTotalByCinema(@RequestParam Long idCinema) {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                if (response.getRoles().contains("ROLE_ADMIN")) {
                    return ResponseEntity.ok(APIResponse.<RevenueResponse>builder()
                            .result(bookingService.revenueTotalByCinema(idCinema))
                            .build());
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<RevenueResponse>builder()
                                    .code(401)
                                    .message("401 UNAUTHORIZED 5")
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<RevenueResponse>builder()
                                .code(401)
                                .message("401 UNAUTHORIZED 3")
                                .build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<RevenueResponse>builder()
                            .code(401)
                            .message(e.getMessage())
                            .build());
        }
    }
    //Thống kê doanh thu theo tháng
    @GetMapping("/revenueTotalByMonth")
    public ResponseEntity<APIResponse<RevenueResponse>> revenueTotalByMonth(@RequestParam int month) {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                if (response.getRoles().contains("ROLE_ADMIN")) {
                    return ResponseEntity.ok(APIResponse.<RevenueResponse>builder()
                            .result(bookingService.revenueTotalByMonth(month))
                            .build());
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<RevenueResponse>builder()
                                    .code(401)
                                    .message("401 UNAUTHORIZED 5")
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<RevenueResponse>builder()
                                .code(401)
                                .message("401 UNAUTHORIZED 3")
                                .build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<RevenueResponse>builder()
                            .code(401)
                            .message(e.getMessage())
                            .build());
        }
    }
}
