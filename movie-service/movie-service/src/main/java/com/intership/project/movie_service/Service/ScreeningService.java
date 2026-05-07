package com.intership.project.movie_service.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intership.project.movie_service.DTO.Reponse.*;
import com.intership.project.movie_service.DTO.Request.EditScreeningRequest;
import com.intership.project.movie_service.DTO.Request.FindScreeningRequest;
import com.intership.project.movie_service.DTO.Request.ScreeningRequest;
import com.intership.project.movie_service.Error.AppException;
import com.intership.project.movie_service.Error.ErrorCode;
import com.intership.project.movie_service.Repository.MovieRepo;
import com.intership.project.movie_service.Repository.ScreeningRepo;
import com.intership.project.movie_service.model.Movie;
import com.intership.project.movie_service.model.Screening;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@CacheConfig(cacheNames = "ScreeningResponse")
public class ScreeningService {
    @Autowired
    private ScreeningRepo screeningRepo;
    @Autowired
    private MovieRepo movieRepo;
    @Autowired
    private MovieService movieService;

    private final String CINEMA_SERVICE = "http://booking-service";
    @Autowired
    RestTemplate restTemplate;

    //Lấy screening theo id
    public ScreeningHasIdResponse getScreeingById(Long id) {
        Screening screening = screeningRepo.findScreeningById(id);
        if (screening == null) throw new AppException(ErrorCode.SCREENING_NOT_EXITS);
        Movie movie = movieRepo.findMovieById(screening.getMovieId());
        if (!movieRepo.existsMovieById(movie.getId())) throw new AppException(ErrorCode.MOVIE_NOT_EXIST);
        return ScreeningHasIdResponse.builder()
                .id(screening.getId())
                .idCinema(screening.getIdCinema())
                .timeStart(screening.getTimeStart())
                .timeFinish(screening.getTimeFinish())
                .dateScreening(screening.getDateScreening())
                .movieName(movie.getName())
                .roomName(screening.getRoomName())
                .price(screening.getPrice())
                .build();
    }
    @CacheEvict(allEntries = true)
    public APIResponse<ScreeningResponse> addScreening(ScreeningRequest screening) {
        try {
            //Lấy token để gửi đi
            HttpServletRequest request =
                    ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                            .getRequest();
            String headerAuth = request.getHeader("Authorization");
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", headerAuth); // Thường là "Bearer <token>"
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            //
            ResponseEntity<APIResponse> response = restTemplate.exchange(CINEMA_SERVICE + "/Cinema/" + screening.getIdCinema(), HttpMethod.GET, entity, APIResponse.class);
            APIResponse apiResponse = response.getBody();
            ObjectMapper mapper = new ObjectMapper();
            CinemaResponse cinemas = mapper.convertValue(apiResponse.getResult(), CinemaResponse.class);

            //Check cinema room contain room request
            Set<ScreeningRoomResponse> rooms = cinemas.getScreeningRooms();
            List<String> roomNames = new ArrayList<>();
            for (ScreeningRoomResponse room : rooms) {
                roomNames.add(room.getRoomName());
            }
            if (!roomNames.contains(screening.getRoomName())) throw new AppException(ErrorCode.ROOM_NOT_EXIST);
            //---------------
            if (screeningRepo.existsScreeningByTimeAndRoomName(screening.getTimeStart(), screening.getTimeFinish(), screening.getDateScreening(), screening.getRoomName(), screening.getIdCinema()))
                throw new AppException(ErrorCode.SCREENING_EXITS);
            if (!movieRepo.existsMovieById(screening.getMovieId()))
                throw new AppException(ErrorCode.MOVIE_NOT_EXIST);
            Movie m = movieService.findMovieById(screening.getMovieId());
            if (screening.getDateScreening().before(m.getReleaseDate()))
                throw new AppException(ErrorCode.TIME_SCREENING_BEFORE_RELEASE_MOVIE);
            if (screening.getDateScreening().before(Date.valueOf(LocalDate.now())))
                throw new AppException(ErrorCode.TIME_SCREENING_BEFORE_CURRENT);

            Movie movie = movieService.findMovieById(screening.getMovieId());
            if (movie == null) throw new AppException(ErrorCode.MOVIE_NOT_EXIST);

            Screening s = Screening.builder()
                    .movieId(screening.getMovieId())
                    .status(true)
                    .timeStart(screening.getTimeStart())
                    .timeFinish(screening.getTimeFinish())
                    .idCinema(screening.getIdCinema())
                    .dateScreening(screening.getDateScreening())
                    .roomName(screening.getRoomName())
                    .price(screening.getPrice())
                    .build();
            screeningRepo.save(s);
            return APIResponse.<ScreeningResponse>builder()
                    .result(ScreeningResponse.builder()
                            .id(s.getId())
                            .movieName(movie.getName())
                            .roomName(screening.getRoomName())
                            .idCinema(s.getIdCinema())
                            .timeStart(screening.getTimeStart())
                            .timeFinish(screening.getTimeFinish())
                            .dateScreening(screening.getDateScreening())
                            .price(screening.getPrice()).
                            build())
                    .build();
        } catch (HttpClientErrorException |
                 HttpServerErrorException ex) {
            // bắt lỗi và vẫn trả về APIResponse => lấy body JSON parse lại
            String errorBody = ex.getResponseBodyAsString();
            try {
                ObjectMapper mapper = new ObjectMapper();
                return mapper.readValue(errorBody, new TypeReference<APIResponse<ScreeningResponse>>() {
                });
            } catch (Exception e) {
                throw new RuntimeException("Cannot parse error response: " + errorBody);
            }
        }
    }
    @Cacheable
    public List<Screening> screeningList() {
        return screeningRepo.findAllScreening();
    }
    public List<ScreeningResponse> screeningListByDate(Date date) {
        Set<Screening> s = screeningRepo.findScreeningByDate(date);
        List<ScreeningResponse> responses = new ArrayList<>();
        for (Screening screening : s) {
            Movie m = movieService.findMovieById(screening.getMovieId());
            ScreeningResponse screeningResponse = ScreeningResponse.builder()
                    .id(screening.getId())
                    .roomName(screening.getRoomName())
                    .movieName(m.getName())
                    .timeStart(screening.getTimeStart())
                    .timeFinish(screening.getTimeFinish())
                    .dateScreening(screening.getDateScreening())
                    .price(screening.getPrice())
                    .build();
            responses.add(screeningResponse);
        }
        return responses;
    }
    public List<ScreeningResponse> screeningListByIdMovie(Long idMovie) {
        Set<Screening> s = screeningRepo.findScreeningByMovieId(idMovie);
        List<ScreeningResponse> responses = new ArrayList<>();
        for (Screening screening : s) {
            Movie m = movieService.findMovieById(screening.getMovieId());
            ScreeningResponse screeningResponse = ScreeningResponse.builder()
                    .id(screening.getId())
                    .roomName(screening.getRoomName())
                    .movieName(m.getName())
                    .timeStart(screening.getTimeStart())
                    .idCinema(screening.getIdCinema())
                    .timeFinish(screening.getTimeFinish())
                    .dateScreening(screening.getDateScreening())
                    .price(screening.getPrice())
                    .build();
            responses.add(screeningResponse);
        }
        return responses;
    }

    //Lấy ra danh sách rạp theo idMovie
    public Set<CinemaResponse> cinemaListByIdMovie(Long idMovie) {
        Set<Screening> s = screeningRepo.findScreeningByMovieId(idMovie);
        List<Long> ids = new ArrayList<>();
        for (Screening screening : s) {
            ids.add(screening.getIdCinema());
        }
        ResponseEntity<List> responses = restTemplate.postForEntity(CINEMA_SERVICE + "/Cinema/getCinemaListByIdList", ids, List.class);
        List<CinemaResponse> result = responses.getBody();
        Set<CinemaResponse> re = new HashSet<>(result);
        return re;
    }

    //get MovieList By idCinema
    public Set<MovieResponse> getMovieListByIdCinema(Long idCinema) {
        List<Screening> screeningList = screeningRepo.findScreeningByIdCinema(idCinema);
        Set<MovieResponse> result = new HashSet<>();
        for (Screening s : screeningList) {
            Movie m = movieService.findMovieById(s.getMovieId());
            MovieResponse mp = MovieResponse.builder()
                    .id(m.getId())
                    .name(m.getName())
                    .description(m.getDescription())
                    .releaseDate(m.getReleaseDate())
                    .kind(m.getKind())
                    .status(m.isStatus())
                    .build();
            result.add(mp);
        }
        return result;
    }

    //Select screening by idMovie and idScreening
    public List<ScreeningResponse> findScreeningByIdMovieAndIdScreening(Long idMovie, Long idCinema) {
        List<Screening> screeningList = screeningRepo.findScreeningByMovieIdAndIdCinema(idCinema, idMovie);
        List<ScreeningResponse> screeningResponses = new ArrayList<>();
        for (Screening s : screeningList) {
            Movie m = movieService.findMovieById(s.getMovieId());
            ScreeningResponse sp = ScreeningResponse.builder()
                    .id(s.getId())
                    .idCinema(s.getIdCinema())
                    .dateScreening(s.getDateScreening())
                    .timeStart(s.getTimeStart())
                    .timeFinish(s.getTimeFinish())
                    .roomName(s.getRoomName())
                    .movieName(m.getName())
                    .price(s.getPrice())
                    .build();
            screeningResponses.add(sp);
        }
        return screeningResponses;
    }

    //delete screening
    @CacheEvict(allEntries = true)
    public boolean deleteScreening(Long idScreening) {
        if (!screeningRepo.existsScreeningById(idScreening))
            throw new AppException(ErrorCode.SCREENING_NOT_EXITS);
        return screeningRepo.deleteScreening(idScreening) > 0;
    }

    //Sửa Time và roomScreening
    @CacheEvict(allEntries = true)
    public ScreeningResponse alterScreening(EditScreeningRequest request) {
        if (!screeningRepo.existsScreeningById(request.getIdScreening()))
            throw new AppException(ErrorCode.SCREENING_NOT_EXITS);
        Screening screening = screeningRepo.findScreeningById(request.getIdScreening());
        if (request.getTimeStart() != null) {
            screening.setTimeStart(request.getTimeStart());
        }
        if (request.getTimeFinish() != null) {
            screening.setTimeFinish(request.getTimeFinish());
        }
        if (request.getDateScreening() != null) {
            screening.setDateScreening(request.getDateScreening());
        }
        if (!request.getRoomScreening().isEmpty()) {
            screening.setRoomName(request.getRoomScreening());
        }
        if (request.getPrice() != 0) {
            screening.setPrice(request.getPrice());
        }
        Screening after = screeningRepo.save(screening);
        Movie m = movieService.findMovieById(after.getMovieId());
        return ScreeningResponse.builder()
                .id(after.getId())
                .roomName(after.getRoomName())
                .movieName(m.getName())
                .timeStart(after.getTimeStart())
                .timeFinish(after.getTimeFinish())
                .dateScreening(after.getDateScreening())
                .price(after.getPrice())
                .build();

    }

    //Select screening by cinema
    public List<ScreeningResponse> getScreeningByIdCinema(Long idCinema) {
        List<Screening> screeningList = screeningRepo.findScreeningByIdCinema(idCinema);
        List<ScreeningResponse> result = new ArrayList<>();
        if (screeningList.isEmpty()) throw new AppException(ErrorCode.SCREENING_NOT_EXITS);
        for (Screening screening : screeningList) {
            Movie m = movieRepo.findMovieById(screening.getMovieId());
            ScreeningResponse screeningResponse = ScreeningResponse.builder()
                    .idCinema(screening.getIdCinema())
                    .id(screening.getId())
                    .dateScreening(screening.getDateScreening())
                    .timeFinish(screening.getTimeFinish())
                    .timeStart(screening.getTimeStart())
                    .price(screening.getPrice())
                    .movieName(m.getName())
                    .roomName(screening.getRoomName())
                    .build();
            result.add(screeningResponse);
        }
        return result;
    }

    //Select All date have screening
    public Set<Date> dates() {
        List<Screening> screenings = screeningRepo.findAllScreening();
        Set<Date> dateList = new HashSet<>();
        for (Screening s : screenings) {
            dateList.add(s.getDateScreening());
        }
        return dateList;
    }

    //Sellect movie by date
    public Set<MovieResponse> movieResponsesByDate(Date date) {
        Set<Screening> screenings = screeningRepo.findScreeningByDate(date);
        Set<MovieResponse> movieResponses = new HashSet<>();
        for (Screening s : screenings) {
            Movie m = movieRepo.findMovieById(s.getMovieId());
            MovieResponse mr = MovieResponse.builder()
                    .name(m.getName())
                    .releaseDate(m.getReleaseDate())
                    .kind(m.getKind())
                    .status(m.isStatus())
                    .description(m.getDescription())
                    .id(m.getId())
                    .build();
            movieResponses.add(mr);
        }
        return movieResponses;
    }

    //Select CinemaList By Date and IdMovie
    public CinemaResponse getCinema(Long id) {
        try {
            //Lấy token để gửi đi
            HttpServletRequest request =
                    ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                            .getRequest();
            String headerAuth = request.getHeader("Authorization");
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", headerAuth); // Thường là "Bearer <token>"
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            ResponseEntity<APIResponse> response = restTemplate.exchange(CINEMA_SERVICE + "/Cinema/" + id, HttpMethod.GET, entity, APIResponse.class);
            APIResponse apiResponse = response.getBody();
            ObjectMapper mapper = new ObjectMapper();
            CinemaResponse cinema = mapper.convertValue(apiResponse.getResult(), CinemaResponse.class);
            return cinema;
        } catch (HttpClientErrorException |
                 HttpServerErrorException ex) {
            // bắt lỗi và vẫn trả về APIResponse => lấy body JSON parse lại
            String errorBody = ex.getResponseBodyAsString();
            try {
                ObjectMapper mapper = new ObjectMapper();
                return mapper.readValue(errorBody, new TypeReference<CinemaResponse>() {
                });
            } catch (Exception e) {
                throw new RuntimeException("Cannot parse error response: " + errorBody);
            }
        }
    }

    public List<CinemaResponse> getCinemaListByDateAndIdMovie(Date date, Long idMovie) {
        List<Screening> screeningList = screeningRepo.findScreeningByDateScreeningAndMovieId(date, idMovie);
        List<CinemaResponse> cinemaResponses = new ArrayList<>();
        if (screeningList.isEmpty()) return cinemaResponses;

        for (Screening screening : screeningList) {
            CinemaResponse cinema = getCinema(screening.getIdCinema());
            cinemaResponses.add(cinema);
        }
        return cinemaResponses;
    }

    //Select Screening by date By Movie By Cinema
    public List<ScreeningResponse> getScreeningByDateByIdMovieByCinema(FindScreeningRequest request) {
        List<Screening> screeningList = screeningRepo.findScreeningByDateScreeningAndMovieIdAndIdCinema(request.getDate(), request.getIdMovie(), request.getIdCinema());
        List<ScreeningResponse> screeningResponses = new ArrayList<>();
        for (Screening s : screeningList) {
            Movie m = movieService.findMovieById(s.getMovieId());
            ScreeningResponse sp = ScreeningResponse.builder()
                    .id(s.getId())
                    .idCinema(s.getIdCinema())
                    .dateScreening(s.getDateScreening())
                    .price(s.getPrice())
                    .movieName(m.getName())
                    .roomName(s.getRoomName())
                    .timeStart(s.getTimeStart())
                    .timeFinish(s.getTimeFinish())
                    .build();
            screeningResponses.add(sp);
        }
        return screeningResponses;
    }

    public RevenueByMovieResponse idScreeningByIdMovie(Long idMovie){
        Set<Screening> screeningList = screeningRepo.findScreeningByMovieId(idMovie);
        Movie m = movieRepo.findMovieById(idMovie);
        List<Long> result = new ArrayList<>();
        for(Screening s : screeningList){
            result.add(s.getId());
        }
        RevenueByMovieResponse rp = RevenueByMovieResponse.builder()
                .id(result)
                .name(m.getName())
                .build();
        return rp;
    }
    public List<Long> idScreeningByIdCinema(Long idCinema){
        List<Screening> screeningList = screeningRepo.findScreeningByIdCinema(idCinema);
        List<Long> result = new ArrayList<>();
        for (Screening s : screeningList){
            result.add(s.getId());
        }
        return result;
    }

}
