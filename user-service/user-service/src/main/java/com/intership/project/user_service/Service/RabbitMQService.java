package com.intership.project.user_service.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RabbitMQService {
     ObjectMapper objectMapper = new ObjectMapper();

    @RabbitListener(queues = "informEmail2Queue")
    public void reciveInform(String json) throws JsonProcessingException {
        String inform = objectMapper.readValue(json,String.class);
        System.out.println(inform);

    }
}
