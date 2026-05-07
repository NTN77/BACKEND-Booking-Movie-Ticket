package com.intership.project.booking_service.Repository;

import com.intership.project.booking_service.Model.RowSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface RowSeatRepository extends JpaRepository<RowSeat,Integer> {

    boolean existsRowSeatByRowName(String rowName);
    RowSeat findRowSeatsByRowName(String rowName);
    @Transactional
    @Modifying
    @Query("UPDATE RowSeat r SET r.seatCount = :rowCountNew WHERE r.rowName =:rowName")
    public int updateRowCount(@Param("rowCountNew") int rowCountNew,@Param("rowName") String rowName);
}
