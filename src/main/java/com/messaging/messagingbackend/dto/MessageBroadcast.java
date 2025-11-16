package com.messaging.messagingbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageBroadcast {
    // Message info
    private Long id;
    private Long channelId;
    private String content;
    private LocalDateTime createdAt;

    // Sender info (so clients can display "Wilson: Hello!")
    private Long senderId;
    private String senderFirstName;
    private String senderLastName;
    private String senderEmail;
}