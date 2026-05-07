package com.intership.chatAdmin_service.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class MessageResponse {
    private Long userIdSend;
    private Long userIdTo;
    private String content;
    private LocalDateTime createAt;


}
