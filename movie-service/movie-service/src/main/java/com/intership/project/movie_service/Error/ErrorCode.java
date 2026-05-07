package com.intership.project.movie_service.Error;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public enum ErrorCode {
    //Movie
    MOVIE_EXIST(700,"Movie exist!",HttpStatus.NOT_FOUND),
    MOVIE_NOT_EXIST(701,"Movie not exist!",HttpStatus.NOT_FOUND),

    //Screening
    SCREENING_EXITS(800,"Screening exist.Because conflix time and screening room!",HttpStatus.CONFLICT),
    SCREENING_NOT_EXITS(801,"Screening not exits!",HttpStatus.NOT_FOUND),
    TIME_SCREENING_BEFORE_CURRENT(802,"Time screeing not before current!",HttpStatus.NOT_FOUND),
    TIME_SCREENING_BEFORE_RELEASE_MOVIE(803,"Time screening not before release time movie!" ,HttpStatus.NOT_FOUND),

    //Cinema
    CINEMA_NOT_EXIST(770,"Cinema not exits!",HttpStatus.NOT_FOUND),
    ROOM_NOT_EXIST(771,"Room not exits!",HttpStatus.NOT_FOUND),

    ;
    int code;
    String message;
    HttpStatus httpStatus;
}
