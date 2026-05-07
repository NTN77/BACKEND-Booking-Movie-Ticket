package com.intership.project.movie_service.Controller;

import com.intership.project.movie_service.DTO.Reponse.*;
import com.intership.project.movie_service.DTO.Request.FindScreeningRequest;
import com.intership.project.movie_service.Error.AppException;
import com.intership.project.movie_service.Service.AuthService;
import com.intership.project.movie_service.Service.MovieService;
import com.intership.project.movie_service.Service.ScreeningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.sql.Date;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/procedure")
public class ProcedureBookingController {
    @Autowired
    AuthService authService;
    @Autowired
    MovieService movieService;
    @Autowired
    ScreeningService screeningService;

    //1B1
    @GetMapping("/movie")
    public ResponseEntity<APIResponse<List<MovieResponse>>> getMovieList() {
        try {
            IntrospectResponse introspect = authService.introspect();
            if (introspect.isValid()) {
                List<MovieResponse> movieList = movieService.getMovieList();
                return ResponseEntity.ok(APIResponse.<List<MovieResponse>>builder().result(movieList).build());
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<List<MovieResponse>>builder()
                                .code(401)
                                .message("401 Unauthorized")
                                .build());
            }
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<List<MovieResponse>>builder()
                            .code(400)
                            .message("Token invalid!")
                            .build());
        }
    }

    //1B2_find Cinema by IdMovie
    @GetMapping("/movie/cinema/{idMovie}")
    public ResponseEntity<APIResponse<Set<CinemaResponse>>> findCinemaByIdMovie(@PathVariable Long idMovie) {
        IntrospectResponse response = authService.introspect();
        if (response.isValid()) {
            try {
                Set<CinemaResponse> cinemaResponses = screeningService.cinemaListByIdMovie(idMovie);
                return ResponseEntity.ok(APIResponse.<Set<CinemaResponse>>builder()
                        .result(cinemaResponses)
                        .build());
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(APIResponse.<Set<CinemaResponse>>builder()
                                .message(e.getMessage())
                                .build());
            }
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<Set<CinemaResponse>>builder()
                            .message("401 UNAUTHORIZED").build());
        }
    }


    //1B3 DS screening by idMovie and idCinema
    @GetMapping("/movie/cinema/screening/{idMovie}/{idCinema}")
    public ResponseEntity<APIResponse<List<ScreeningResponse>>> findScreeningByIdMovieAndIdCinema(@PathVariable Long idMovie, @PathVariable Long idCinema) {
        try {
            IntrospectResponse introspectResponse = authService.introspect();
            if (introspectResponse.isValid()) {
                List<ScreeningResponse> result = screeningService.findScreeningByIdMovieAndIdScreening(idMovie, idCinema);
                return ResponseEntity.ok(APIResponse.<List<ScreeningResponse>>builder()
                        .result(result)
                        .build());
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

    // Top2
    //2B2) Get Movie by idCinema
    @GetMapping("/cinema/movie/{idCinema}")
    public ResponseEntity<APIResponse<Set<MovieResponse>>> getMovieByCinema(@PathVariable Long idCinema) {
        IntrospectResponse introspectResponse = authService.introspect();
        if (introspectResponse.isValid()) {
            Set<MovieResponse> movieResponses = screeningService.getMovieListByIdCinema(idCinema);
            return ResponseEntity.ok(APIResponse.<Set<MovieResponse>>builder()
                    .result(movieResponses).build());
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<Set<MovieResponse>>builder()
                            .message("401 UNAUTHORIZED").build());
        }
    }

    //2B3 DS screening by idMovie and idCinema
    @GetMapping("/cinema/movie/screening/{idCinema}/{idMovie}")
    public ResponseEntity<APIResponse<List<ScreeningResponse>>> findScreeningByIdMovieAndIdCinema2(@PathVariable Long idMovie, @PathVariable Long idCinema) {
        IntrospectResponse introspectResponse = authService.introspect();
        if (introspectResponse.isValid()) {
            List<ScreeningResponse> result = screeningService.findScreeningByIdMovieAndIdScreening(idMovie, idCinema);
            return ResponseEntity.ok(APIResponse.<List<ScreeningResponse>>builder()
                    .result(result)
                    .build());
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<List<ScreeningResponse>>builder()
                            .message("401 UNAUTHORIZED").build());
        }
    }

    //3B1 select date set
    @GetMapping("/date")
    public ResponseEntity<APIResponse<Set<Date>>> getDateList() {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                Set<Date> result = screeningService.dates();
                return ResponseEntity.ok(APIResponse.<Set<Date>>builder()
                        .result(result)
                        .build());
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<Set<Date>>builder()
                                .message("401 UNAUTHORIZED")
                                .build());
            }
        } catch (AppException appException) {
            return ResponseEntity.status(appException.getError().getCode())
                    .body(APIResponse.<Set<Date>>builder()
                            .message(appException.getMessage())
                            .build());
        }
    }

    //3.2 Select movie by date
    @PostMapping("/date/movie")
    public ResponseEntity<APIResponse<Set<MovieResponse>>> getMovieByDate(@RequestParam Date date) {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                Set<MovieResponse> movieResponses = screeningService.movieResponsesByDate(date);
                return ResponseEntity.ok(APIResponse.<Set<MovieResponse>>builder()
                        .result(movieResponses)
                        .build());
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<Set<MovieResponse>>builder()
                                .message("401 UNAUTHORIZED")
                                .build());
            }
        } catch (AppException appException) {
            return ResponseEntity.status(appException.getError().getCode())
                    .body(APIResponse.<Set<MovieResponse>>builder()
                            .message(appException.getError().getMessage())
                            .build());
        }
    }

    //3b3 Select cinema by date by movie
    @PostMapping("/date/movie/cinema")
    public ResponseEntity<APIResponse<List<CinemaResponse>>> getCinemaByDateAndMovie(@RequestParam Date date, @RequestParam Long idMovie) {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                List<CinemaResponse> cinemaResponses = screeningService.getCinemaListByDateAndIdMovie(date, idMovie);
                return ResponseEntity.ok(APIResponse.<List<CinemaResponse>>builder()
                        .result(cinemaResponses)
                        .build());
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<List<CinemaResponse>>builder()
                                .message("401 UNAUTHORIZED")
                                .build());
            }
        } catch (Exception a) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<List<CinemaResponse>>builder()
                            .message("401 UNAUTHORIZED")
                            .build());
        }
    }

    //3b4 select screening by date by movie by cinema
    @PostMapping("/date/movie/cinema/screening")
    public ResponseEntity<APIResponse<List<ScreeningResponse>>> findScreeningByDateByMovieByCinema(@RequestBody FindScreeningRequest request) {
        try {
            IntrospectResponse response = authService.introspect();
            if (response.isValid()) {
                List<ScreeningResponse> screeningResponses = screeningService.getScreeningByDateByIdMovieByCinema(request);
                return ResponseEntity.ok(APIResponse.<List<ScreeningResponse>>builder()
                        .result(screeningResponses)
                        .build());
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<List<ScreeningResponse>>builder()
                                .message("401 UNAUTHORIZED")
                                .build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<List<ScreeningResponse>>builder()
                            .message("401 UNAUTHORIZED")
                            .build());
        }
    }
}
