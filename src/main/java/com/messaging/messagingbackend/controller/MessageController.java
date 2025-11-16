package com.messaging.messagingbackend.controller;

import com.messaging.messagingbackend.dto.CreateMessageRequest;
import com.messaging.messagingbackend.dto.MessageBroadcast;
import com.messaging.messagingbackend.entities.User;
import com.messaging.messagingbackend.service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/channels/{channelId}/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @GetMapping
    public ResponseEntity<List<MessageBroadcast>> getMessages(@PathVariable Long channelId) {
        return ResponseEntity.ok(messageService.getMessagesForChannel(channelId));
    }

    @PostMapping
    public ResponseEntity<MessageBroadcast> createMessage(
            @PathVariable Long channelId,
            @Valid @RequestBody CreateMessageRequest request,
            Authentication authentication
    ) {
        User currentUser = (User) authentication.getPrincipal();
        return ResponseEntity.ok(messageService.createMessage(channelId, request, currentUser));
    }
}