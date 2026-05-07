package com.intership.project.movie_service.Service;

import com.intership.project.movie_service.DTO.Reponse.MovieResponse;
import com.intership.project.movie_service.DTO.Request.MovieRequest;
import com.intership.project.movie_service.Error.AppException;
import com.intership.project.movie_service.Error.ErrorCode;
import com.intership.project.movie_service.Repository.MovieRepo;
import com.intership.project.movie_service.model.Movie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@CacheConfig(cacheNames = {"Movie"})
public class MovieService {

    @Autowired
    RestTemplate restTemplate;
    @Autowired
    private MovieRepo movieRepo;

    //Xóa phim
    @CacheEvict(allEntries = true)
    public boolean deleteMovie(Long movieId) {
        if(!movieRepo.existsMovieById(movieId))
            throw new AppException(ErrorCode.MOVIE_NOT_EXIST);
        return movieRepo.deleteMovie(movieId) > 0;
    }

    @CacheEvict(allEntries = true)
    public MovieResponse addMovie(MovieRequest movie) {
        if(movieRepo.existsMovieByName(movie.getName())) throw new AppException(ErrorCode.MOVIE_EXIST);
        Movie movie1 = Movie.builder()
                .name(movie.getName())
                .description(movie.getDescription())
                .kind(movie.getKind())
                .status(true)
                .releaseDate(movie.getReleaseDate())
                .createAt(LocalDateTime.now())
                .build();
        movieRepo.save(movie1);
        return MovieResponse.builder()
                .name(movie.getName())
                .description(movie.getDescription())
                .kind(movie.getKind())
                .status(true)
                .releaseDate(movie.getReleaseDate())
                .build();
    }
    @Cacheable()
    public List<MovieResponse> getMovieList() {
        List<Movie> movies = movieRepo.findAllMovie();
        List<MovieResponse> responses = new ArrayList<>();
        for(Movie m : movies){
           MovieResponse movieResponse = MovieResponse.builder()
                   .id(m.getId())
                   .name(m.getName())
                   .description(m.getDescription())
                   .kind(m.getKind())
                   .status(m.isStatus())
                   .releaseDate(m.getReleaseDate())
                   .build();
           responses.add(movieResponse);
        }
        return responses;
    }
    @Cacheable(key = "#id")
    public Movie findMovieById(Long id) {
        return movieRepo.findMovieById(id);
    }
    public MovieResponse findMovieResponseById(Long id){
        if(!movieRepo.existsMovieById(id))throw new AppException(ErrorCode.MOVIE_NOT_EXIST);
        Movie movie = movieRepo.findMovieById(id);
        return MovieResponse.builder()
                .status(movie.isStatus())
                .name(movie.getName())
                .description(movie.getDescription())
                .kind(movie.getKind())
                .releaseDate(movie.getReleaseDate())
                .build();
    }

    //Lọc phim theo kind
    public List<MovieResponse> findMoviesByKind(String kind){
        List<MovieResponse> movieResponses = new ArrayList<>();
        List<Movie> movies = movieRepo.findMoviesByKind(kind);
        for (Movie m : movies){
            MovieResponse movieResponse = MovieResponse.builder()
                    .name(m.getName())
                    .kind(m.getKind())
                    .description(m.getDescription())
                    .status(m.isStatus())
                    .releaseDate(m.getReleaseDate())
                    .build();
            movieResponses.add(movieResponse);
        }
        return movieResponses;
    }
}
