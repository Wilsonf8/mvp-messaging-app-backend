package com.messaging.messagingbackend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateChannelRequest {

    @NotBlank(message = "Channel name is required")
    private String name;
}