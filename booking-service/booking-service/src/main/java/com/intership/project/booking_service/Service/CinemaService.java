package com.intership.project.booking_service.Service;

import com.intership.project.booking_service.DTO.Response.CinemaResponse;
import com.intership.project.booking_service.DTO.Response.UpdateStatusCinemaResponse;
import com.intership.project.booking_service.DTO.Resquest.AlterCinemaRequest;
import com.intership.project.booking_service.DTO.Resquest.CinemaRequest;
import com.intership.project.booking_service.Error.AppException;
import com.intership.project.booking_service.Error.ErrorCode;
import com.intership.project.booking_service.Model.Cinema;
import com.intership.project.booking_service.Model.ScreeningRoom;
import com.intership.project.booking_service.Repository.CinemaRepository;
import com.intership.project.booking_service.Repository.ScreeningRoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CinemaService {
    //Mới sửa bên screening tới addScreening
    @Autowired
    CinemaRepository cinemaRepository;
    @Autowired
    ScreeningRoomRepository screeningRoomRepository;
    public List<CinemaResponse> getCinemaHD(){
        List<Cinema> cinemaList = cinemaRepository.getCinemaHD();
        List<CinemaResponse> cinemaResponses = new ArrayList<>();
        for (Cinema cinema : cinemaList){
            CinemaResponse cinemaResponse = CinemaResponse.builder()
                    .id(cinema.getId())
                    .cinemaName(cinema.getCinemaName())
                    .address(cinema.getAddress())
                    .screeningRooms(cinema.getScreeningRooms())
                    .status(cinema.isStatus())
                    .build();
            cinemaResponses.add(cinemaResponse);
        }
        return cinemaResponses;
    }
    //find cinema by id
    public CinemaResponse findCinemaById(Long id){
        Cinema cinema = cinemaRepository.findCinemaById(id);
        if(cinema == null) throw new AppException(ErrorCode.CINEMA_NOT_EXIST);
        if(!cinema.isStatus()) throw new AppException(ErrorCode.CINEMA_OUT_OF_SERVICE);
        return CinemaResponse.builder()
                .id(id)
                .cinemaName(cinema.getCinemaName())
                .status(cinema.isStatus())
                .screeningRooms(cinema.getScreeningRooms())
                .address(cinema.getAddress())
                .build();
    }
    //find cinema by List<id>
    public List<CinemaResponse> findCinemaListByIdList(List<Long> ids){
        List<CinemaResponse> cinemaResponses = new ArrayList<>();
        for(Long id : ids){
            CinemaResponse cinemaResponse = findCinemaById(id);
            cinemaResponses.add(cinemaResponse);
        }
        return cinemaResponses;
    }
    //Tạo cinema
    public Cinema createCinema(CinemaRequest request){
        Set<String> roomsName = request.getScreeningRooms();
        Set<ScreeningRoom> screeningRoomsNew = new HashSet<>();
        for(String s : roomsName){
            ScreeningRoom screeningRoom = screeningRoomRepository.findScreeningRoomByRoomName(s);
            screeningRoomsNew.add(screeningRoom);
        }
        Cinema cinema = Cinema.builder()
                .cinemaName(request.getCinemaName())
                .address(request.getAddress())
                .status(true)
                .screeningRooms(screeningRoomsNew)
                .createAt(LocalDateTime.now())
                .build();
        return cinemaRepository.save(cinema);
    }

    //Ngưng/Mở hoạt động của rạp
    //Chỉ cần idCinema và sẽ xem rạp đó đang ở trạng thái nào thì ngược lại
    public UpdateStatusCinemaResponse updateStatusCinema(Long id){
        Cinema cinema = cinemaRepository.findCinemaById(id);
        if(cinema == null ) throw new AppException(ErrorCode.CINEMA_NOT_EXIST);
        boolean statusCinema = cinema.isStatus();
        boolean update = cinemaRepository.updateStatusCinema(!statusCinema,id) > 0;
        if(update){
            return UpdateStatusCinemaResponse.builder()
                    .cinemaName(cinema.getCinemaName())
                    .statusCinema(statusCinema ? "Ngưng hoạt động" : "Hoạt động")
                    .build();
        }else{
            throw new AppException(ErrorCode.ERROR_UPDATE);
        }

    }
    //Method edit information of cinema
    public Cinema editCinema(AlterCinemaRequest cinemaRequest){
        Cinema cinema = cinemaRepository.findCinemaById(cinemaRequest.getId());
        if(cinema == null) throw new AppException(ErrorCode.CINEMA_NOT_EXIST);
        if(!cinemaRequest.getCinemaName().isEmpty()){
            cinema.setCinemaName(cinemaRequest.getCinemaName());
        }
        if(!cinemaRequest.getAddress().isEmpty()){
            cinema.setAddress(cinemaRequest.getAddress());
        }
        return cinemaRepository.save(cinema);
    }

    //Lấy ra tất cả rạp cho admin
    public List<Cinema> cinemaList(){
        return cinemaRepository.findAll();
    }
}
