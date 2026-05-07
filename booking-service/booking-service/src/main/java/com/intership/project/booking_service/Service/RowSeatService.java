package com.intership.project.booking_service.Service;

import com.intership.project.booking_service.Error.AppException;
import com.intership.project.booking_service.Error.ErrorCode;
import com.intership.project.booking_service.Model.RowSeat;
import com.intership.project.booking_service.Repository.RowSeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RowSeatService {
    @Autowired
    RowSeatRepository repository;
    public RowSeat addRowSeat(RowSeat rowSeat){
        if(repository.existsRowSeatByRowName(rowSeat.getRowName())) throw new AppException(ErrorCode.SEAT_ROW_EXIST);
        return repository.save(rowSeat);
    }

    public boolean updateCountSeat(int countSeatNew , String rowName){
        if(!repository.existsRowSeatByRowName(rowName)) throw new AppException(ErrorCode.SEAT_ROW_NOT_EXIST);
        return repository.updateRowCount(countSeatNew,rowName) > 0;
    }
}
