package com.intership.chatAdmin_service.Controller;

import com.intership.chatAdmin_service.DTO.Response.MessageResponse;
import com.intership.chatAdmin_service.Model.Message;
import com.intership.chatAdmin_service.Repository.ChatAminRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
public class ChatController {
    private final SimpMessagingTemplate messagingTemplate;
    @Autowired
    private ChatAminRepo chatAminRepo;

    public ChatController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }
    @MessageMapping("/chat.private")
    public void sendPrivateMessage(@Payload MessageResponse messageResponse){
        Message message = Message.builder()
                .userIdSend(messageResponse.getUserIdSend())
                .userIdTo(messageResponse.getUserIdTo())
                .content(messageResponse.getContent())
                .createAt(LocalDateTime.now())
                .build();
        chatAminRepo.save(message);
        messagingTemplate.convertAndSendToUser(
                String.valueOf(message.getUserIdTo()),
                "/queue/messages",
                message
        );
    }
}
