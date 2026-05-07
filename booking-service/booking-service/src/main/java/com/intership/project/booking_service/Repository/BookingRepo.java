package com.intership.project.booking_service.Repository;

import com.intership.project.booking_service.Model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface BookingRepo extends JpaRepository<Booking,Long> {
//    @Query("SELECT b from Booking  b where b.userId = :userId AND b.status = true")
//    List<Booking> findBookingsByUserId(@Param("userId") Long userId);
//
//    @Query("SELECT b FROM Booking b WHERE b.userId = :userId AND b.movieId = :movieId AND b.status = true")
//    Booking findBookingByUserIdAndMovieId(@Param("userId") Long userId, @Param("movieId") Long movieId);
//
    @Query("SELECT b from Booking b WHERE b.status = true AND b.id =:idBooking")
    Booking findBookingById(@Param("idBooking") Long idBooking);
    @Modifying
    @Transactional
    @Query("UPDATE Booking booking SET booking.status = false WHERE booking.id =:idBooking")
    int updateCancelBooking(@Param("idBooking") Long idBooking);

    //Lấy ra danh sách booking theo roomScreening
    @Query("SELECT b FROM Booking b WHERE b.status = true AND b.idScreening = :idScreening")
    public List<Booking> findBookingsByIdScreening(@Param("idScreening") Long idScreening);

    //Lấy ra danh sách booking theo emailUser
    @Query("SELECT b FROM Booking b WHERE b.status = true AND b.emailUser = :emailUser")
    public List<Booking> findBookingsByEmailUser(@Param("emailUser") String emailUser);
    //Lấy ra danh sách cancel booking theo emailUser
    @Query("SELECT b FROM Booking b WHERE b.status = false AND b.emailUser = :emailUser")
    public List<Booking> findCancelBookingsByEmailUser(@Param("emailUser") String emailUser);

    //select booking by month
    @Query("SELECT b FROM Booking b WHERE b.status = true")
    public List<Booking> getAllBooking();
}
