package com.intership.project.movie_service.Controller;

import com.intership.project.movie_service.DTO.Reponse.APIResponse;
import com.intership.project.movie_service.DTO.Reponse.IntrospectResponse;
import com.intership.project.movie_service.DTO.Reponse.MovieResponse;
import com.intership.project.movie_service.DTO.Request.MovieRequest;
import com.intership.project.movie_service.Error.AppException;
import com.intership.project.movie_service.Service.AuthService;
import com.intership.project.movie_service.Service.MovieService;
import com.intership.project.movie_service.model.Movie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/movie")
public class MovieController {

    @Autowired
    private MovieService movieService;
    @Autowired
    AuthService authService;

    @GetMapping
    public IntrospectResponse response() {
        return authService.introspect();
    }

    @PostMapping("/addMovie")
    public ResponseEntity<APIResponse<MovieResponse>> addMovie(@RequestBody MovieRequest movie) {
        try {
            IntrospectResponse introspect = authService.introspect();
            if (introspect.isValid()) {
                if (introspect.getRoles().contains("ROLE_ADMIN")) {
                    MovieResponse movie1 = movieService.addMovie(movie);
                    return ResponseEntity.ok(APIResponse.<MovieResponse>builder().result(movie1).build());
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<MovieResponse>builder()
                                    .code(401)
                                    .message("UNAUTHORIZED")
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<MovieResponse>builder()
                                .code(401)
                                .message("UNAUTHORIZED")
                                .build());
            }
        } catch (AppException e) {
            return ResponseEntity.status(e.getError().getCode())
                    .body(APIResponse.<MovieResponse>builder()
                            .message(e.getError().getMessage())
                            .build());

        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<MovieResponse>builder()
                            .code(500)
                            .message("An unexpected error occurred")
                            .build());
        }
    }

    @GetMapping("/getMovieList")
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
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(APIResponse.<List<MovieResponse>>builder()
                            .code(400)
                            .message(ex.getMessage())
                            .build());
        }
    }

    @DeleteMapping("/deleteMovie")
    public ResponseEntity<APIResponse<Boolean>> deleteMovie(@RequestParam Long idMovie) {
        try {
            IntrospectResponse introspect = authService.introspect();
            if (introspect.isValid()) {
                Set<String> roles = introspect.getRoles();
                if (roles.contains("ROLE_ADMIN")) {
                    boolean result = movieService.deleteMovie(idMovie);
                    return ResponseEntity.ok(APIResponse.<Boolean>builder()
                            .result(result).build());
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(APIResponse.<Boolean>builder()
                                    .code(401)
                                    .message("401 Unauthorized")
                                    .build());
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(APIResponse.<Boolean>builder()
                                .code(401)
                                .message("401 Unauthorized")
                                .build());
            }
        } catch (AppException appException) {
            return ResponseEntity.status(appException.getError().hashCode())
                    .body(APIResponse.<Boolean>builder()
                            .message(appException.getError().getMessage())
                            .build());
        } catch (Exception e) {
            return ResponseEntity.status(e.hashCode())
                    .body(APIResponse.<Boolean>builder()
                            .message(e.getMessage())
                            .build());
        }
    }

    //Tìm movie theo id
    @GetMapping("/getMovie/{id}")
    public ResponseEntity<APIResponse<MovieResponse>> getMovieById(@PathVariable Long id) {
        IntrospectResponse response = authService.introspect();
        if (response.isValid()) {
            try {
                MovieResponse movieResponse = movieService.findMovieResponseById(id);
                return ResponseEntity.ok(APIResponse.<MovieResponse>builder()
                        .result(movieResponse)
                        .build());
            }catch (AppException appException){
                return ResponseEntity.status(appException.getError().getCode())
                        .body(APIResponse.<MovieResponse>builder()
                                .message(appException.getError().getMessage())
                                .build());
            }
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<MovieResponse>builder()
                            .message("401 UNAUTHORIZED")
                            .build());
        }
    }

    //Lọc Movie theo kind
    @GetMapping("/filter/{kind}")
    public ResponseEntity<APIResponse<List<MovieResponse>>> filterMovieResponse(@PathVariable String kind){
        IntrospectResponse introspect = authService.introspect();
        if(introspect.isValid()){
            try {
                List<MovieResponse> movieResponses = movieService.findMoviesByKind(kind);
                return ResponseEntity.ok(APIResponse.<List<MovieResponse>>builder()
                                .result(movieResponses)
                        .build());
            }catch (AppException e){
                return ResponseEntity.status(e.getError().getCode())
                        .body(APIResponse.<List<MovieResponse>>builder()
                                .message(e.getMessage())
                                .build());
            }
        }else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(APIResponse.<List<MovieResponse>>builder()
                            .message("401 UNAUTHORIZED")
                            .build());
        }
    }

}
