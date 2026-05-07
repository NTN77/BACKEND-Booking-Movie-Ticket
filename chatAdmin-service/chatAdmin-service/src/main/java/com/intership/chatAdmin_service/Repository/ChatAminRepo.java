package com.intership.chatAdmin_service.Repository;

import com.intership.chatAdmin_service.Model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatAminRepo extends JpaRepository<Message, Long> {
    @Query("SELECT m FROM Message m WHERE " +
            "(m.userIdSend = :userIdSend AND m.userIdTo = :userIdTo)" +
            "OR(m.userIdSend = :userIdTo AND m.userIdTo = :userIdSend)")
    public List<Message> messageHistory(@Param("userIdSend") Long userIdSend ,@Param("userIdTo") Long userIdTo);

    @Query("SELECT m.userIdSend FROM Message m WHERE " +
            "m.userIdTo = :idAdmin")
    public List<Long> userIdSendList(@Param("idAdmin") Long idAdmin);
}
