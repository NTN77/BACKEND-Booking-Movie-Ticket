package com.intership.project.booking_service.Service;

import com.intership.project.booking_service.DTO.Resquest.ScreeningRoomRequest;
import com.intership.project.booking_service.Error.AppException;
import com.intership.project.booking_service.Error.ErrorCode;
import com.intership.project.booking_service.Model.RowSeat;
import com.intership.project.booking_service.Model.ScreeningRoom;
import com.intership.project.booking_service.Repository.RowSeatRepository;
import com.intership.project.booking_service.Repository.ScreeningRoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@CacheConfig(cacheNames = {"ScreenRoom"})
public class ScreenRoomService {
    @Autowired
    ScreeningRoomRepository screeningRoomRepository;
    @Autowired
    RowSeatRepository rowSeatRepository;

    //createScreenRoom
    @CacheEvict(allEntries = true)
    public ScreeningRoom createScreeningRoom(ScreeningRoomRequest request){
        if(screeningRoomRepository.existsScreeningRoomByRoomName(request.getRoomName())) throw new AppException(ErrorCode.SCREENING_ROOM_EXITS);
        List<RowSeat> rowSeats = new ArrayList<>();
        for(String rowSeat: request.getRowSeats()){
            if(!rowSeatRepository.existsRowSeatByRowName(rowSeat)) throw new AppException(ErrorCode.SEAT_ROW_NOT_EXIST);
            RowSeat r = rowSeatRepository.findRowSeatsByRowName(rowSeat);
            rowSeats.add(r);
        }

        ScreeningRoom result = ScreeningRoom.builder()
                .roomName(request.getRoomName())
                .rowSeats(rowSeats)
                .build();
        return screeningRoomRepository.save(result);
    }
    @Cacheable()
    public List<ScreeningRoom> findAll(){
        return screeningRoomRepository.findAll();
    }

    //Xóa rowSeat ra khỏi ScreeningRoom
    @CachePut(key = "#roomName")
    public ScreeningRoom deleteRowSeat(String roomName , String rowName ){

        ScreeningRoom screeningRoom = screeningRoomRepository.findScreeningRoomByRoomName(roomName);
        RowSeat rowSeat = rowSeatRepository.findRowSeatsByRowName(rowName);
        if(rowSeat == null) throw new AppException(ErrorCode.SEAT_ROW_NOT_EXIST);
        if(screeningRoom == null) throw new AppException(ErrorCode.SCREENING_NOT_EXITS);
        List<RowSeat> rowSeats = screeningRoom.getRowSeats();
        if(rowSeats.contains(rowSeat)){
            rowSeats.remove(rowSeat);
            screeningRoom.setRowSeats(rowSeats);
           return screeningRoomRepository.save(screeningRoom);
        }else{
            throw new AppException(ErrorCode.SCREENING_NOT_CONTAINER_SEAT_ROW);
        }
    }
    //Thêm row vào screening
    @CachePut(key = "#roomName")
    public ScreeningRoom addRowInScreening(String roomName , String rowName ){

        ScreeningRoom screeningRoom = screeningRoomRepository.findScreeningRoomByRoomName(roomName);
        RowSeat rowSeat = rowSeatRepository.findRowSeatsByRowName(rowName);
        if(rowSeat == null) throw new AppException(ErrorCode.SEAT_ROW_NOT_EXIST);
        if(screeningRoom == null) throw new AppException(ErrorCode.SCREENING_NOT_EXITS);
        List<RowSeat> rowSeats = screeningRoom.getRowSeats();
        if(!rowSeats.contains(rowSeat)){
            rowSeats.add(rowSeat);
            screeningRoom.setRowSeats(rowSeats);
            return screeningRoomRepository.save(screeningRoom);
        }else{
            throw new AppException(ErrorCode.SCREENING_CONTAINER_SEAT_ROW);
        }
    }
}
