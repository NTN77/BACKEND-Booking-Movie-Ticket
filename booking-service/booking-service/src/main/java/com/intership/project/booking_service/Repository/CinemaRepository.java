package com.intership.project.booking_service.Repository;

import com.intership.project.booking_service.Model.Cinema;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface CinemaRepository extends JpaRepository<Cinema,Long> {
    Cinema findCinemaById(Long id);
    @Query("SELECT c FROM Cinema  c WHERE c.status = true")
    List<Cinema> getCinemaHD();

    //Hàm dùng để thay đổi trạng thái của cinema
    @Transactional
    @Modifying
    @Query("UPDATE Cinema c SET c.status = :status WHERE c.id =:id")
    public int updateStatusCinema(@Param("status") boolean status,@Param("id") Long id);

    @Query(value = "SELECT case when count(c) > 0 then true else false end FROM Cinema c WHERE c.id =:id AND c.status = true")
    boolean existsCinemaById(@Param("id") Long id);
}
