package com.intership.project.movie_service.Repository;

import com.intership.project.movie_service.model.Screening;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.sql.Time;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Repository
public interface ScreeningRepo extends JpaRepository<Screening,Long> {
    @Query("""
        SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END
        FROM Screening m
        WHERE\s
            (
                (:timeStart BETWEEN m.timeStart AND m.timeFinish)
                OR (:timeFinish BETWEEN m.timeStart AND m.timeFinish)
                OR (m.timeStart BETWEEN :timeStart AND :timeFinish)
                OR (m.timeFinish BETWEEN :timeStart AND :timeFinish)
            )
            AND m.dateScreening = :dateScreening
            AND m.status = true
            AND m.roomName = :roomName
            AND m.idCinema = :idCinema
    """)    boolean existsScreeningByTimeAndRoomName(@Param("timeStart") Time timeStart, @Param("timeFinish") Time timeFinish,@Param("dateScreening")Date dateScreening ,@Param("roomName") String roomName , @Param("idCinema") Long idCinema);
    @Query(value = "SELECT case when count(m) > 0 then true else false end FROM Screening m WHERE m.id =:idScreening AND m.status = true")
    boolean existsScreeningById(@Param("idScreening") Long idScreening);
    @Query("SELECT s FROM Screening s WHERE s.status = true AND s.id = :id")
    Screening findScreeningById(@Param("id") Long id);
    @Query("SELECT s FROM Screening s WHERE s.status = true")
    List<Screening> findAllScreening();
    @Query("SELECT s FROM Screening s WHERE s.status = true AND s.dateScreening =:dateScreening")
    Set<Screening> findScreeningByDate(@Param("dateScreening")Date dateScreening);

    @Query("SELECT s FROM Screening s WHERE s.status = true AND s.movieId = :movieId")
    Set<Screening> findScreeningByMovieId(@Param("movieId") Long movieId);

    @Modifying
    @Transactional
    @Query("UPDATE Screening s SET s.status = false WHERE s.id = :idScreening")
    int deleteScreening(@Param("idScreening") Long idScreening);

    @Query("SELECT s FROM Screening s WHERE s.status = true AND s.idCinema = :idCinema")
    List<Screening> findScreeningByIdCinema(@Param("idCinema") Long idCinema);

    @Query("SELECT s FROM Screening s WHERE s.status = true AND s.idCinema = :idCinema AND s.movieId = :idMovie")
    List<Screening> findScreeningByMovieIdAndIdCinema(@Param("idCinema") Long idCinema ,@Param("idMovie") Long idMovie);

    //Select screening by date and idMovie
    @Query("SELECT s FROM Screening s WHERE s.status = true AND s.dateScreening =:date AND s.movieId =:idMovie")
    List<Screening> findScreeningByDateScreeningAndMovieId(@Param("date") Date date , @Param("idMovie") Long idMovie);

    //Select screening by date by idmovie by idcinema
    @Query("SELECT s FROM Screening s WHERE s.status = true AND s.dateScreening =:date " +
            "AND s.movieId =:idMovie AND s.idCinema =:idCinema")
    List<Screening> findScreeningByDateScreeningAndMovieIdAndIdCinema(@Param("date")Date date, @Param("idMovie")Long idMovie,@Param("idCinema") Long idCinema);
}


