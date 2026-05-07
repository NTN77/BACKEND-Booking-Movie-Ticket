package com.intership.chatAdmin_service.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intership.chatAdmin_service.DTO.Request.IdList;
import com.intership.chatAdmin_service.DTO.Response.APIResponse;
import com.intership.chatAdmin_service.DTO.Response.MessageResponse;
import com.intership.chatAdmin_service.DTO.Response.UserResponse;
import com.intership.chatAdmin_service.Model.Message;
import com.intership.chatAdmin_service.Repository.ChatAminRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatAdminService {
    @Autowired
    ChatAminRepo chatAminRepo;

    private static final String USER_SERVICE = "http://user-service";
    @Autowired
    private RestTemplate restTemplate;


    //get message history between two people
    public List<MessageResponse> messageHistory(Long userIdSend, Long userIdTo) {
        List<MessageResponse> messageResponses = new ArrayList<>();
        List<Message> messageList = chatAminRepo.messageHistory(userIdSend, userIdTo);
        for (Message m : messageList) {
            MessageResponse messageResponse = MessageResponse.builder()
                    .userIdSend(m.getUserIdSend())
                    .userIdTo(m.getUserIdTo())
                    .content(m.getContent())
                    .createAt(m.getCreateAt())
                    .build();
            messageResponses.add(messageResponse);
        }
        return messageResponses;
    }

    //List user send message to admin
    public List<UserResponse> userSendMessage(Long idAdmin) {
        List<Long> messageList = chatAminRepo.userIdSendList(idAdmin);
        IdList ids = IdList.builder()
                .idList(messageList).build();
        ResponseEntity<APIResponse> response = restTemplate.postForEntity(USER_SERVICE + "/user/idList",
                ids,
                APIResponse.class);
        APIResponse raw = response.getBody();
        ObjectMapper mapper = new ObjectMapper();
        List<UserResponse> users = mapper.convertValue(
                raw.getResult(),
                new TypeReference<List<UserResponse>>() {}
        );
        System.out.println(users);
        return users;
    }
}
