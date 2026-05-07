package com.intership.project.booking_service.Error;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
@AllArgsConstructor
@NoArgsConstructor
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public enum ErrorCode {
    //RowSeat
    SEAT_ROW_EXIST(700,"seat row exist!", HttpStatus.NOT_FOUND),
    SEAT_ROW_NOT_EXIST(701,"seat row not exist!",HttpStatus.NOT_FOUND),




    //Screening
    SCREENING_ROOM_EXITS(720,"Screening exits!" ,HttpStatus.CONFLICT),
    SCREENING_ROOM_NOT_EXITS(721,"Screening not exits!" ,HttpStatus.CONFLICT),
    ORDER_SEAT_SCREENING_ROOM_INCORRECT(722,"Order seat screening room incorrect!" ,HttpStatus.CONFLICT),


    //
    SCREENING_NOT_CONTAINER_SEAT_ROW(730,"Screening not container seat row",HttpStatus.NOT_FOUND),
    SCREENING_CONTAINER_SEAT_ROW(731,"Screening container seat row",HttpStatus.NOT_FOUND),

    SCREENING_NOT_EXITS(740,"Screening not exist!",HttpStatus.NOT_FOUND),

    //Booking
    SEAT_BOOKING_EXITS(750,"Seat have been booking!", HttpStatus.CONFLICT),
    FAIL_BOOKING_SEAT(751,"Seat book have not correct in Screening Room!", HttpStatus.CONFLICT),
    BOOKING_NOT_EXIST(752,"Booking not exist!",HttpStatus.NOT_FOUND),
    ORDER_SEAT_CONFLICT(753,"Seat order was conflict!", HttpStatus.CONFLICT),
    MOVIE_NOT_EXIST(754,"Movie not exist!", HttpStatus.NOT_FOUND),


    //Cinema
    CINEMA_NOT_EXIST(770,"Cinema not exits!",HttpStatus.NOT_FOUND),
    ERROR_UPDATE(780,"Error update!",HttpStatus.INTERNAL_SERVER_ERROR),
    CINEMA_OUT_OF_SERVICE(771,"Cinema have been out of service!",HttpStatus.NOT_FOUND),


    ;
    int code;
    String message;
    HttpStatus status;

}
