package com.intership.project.booking_service.Repository;

import com.intership.project.booking_service.Model.ScreeningRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ScreeningRoomRepository extends JpaRepository<ScreeningRoom,String> {
    boolean existsScreeningRoomByRoomName(String roomName);

    ScreeningRoom findScreeningRoomByRoomName(String roomName);
}
