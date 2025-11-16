package com.messaging.messagingbackend.service;

import com.messaging.messagingbackend.dto.CreateMessageRequest;
import com.messaging.messagingbackend.dto.MessageBroadcast;
import com.messaging.messagingbackend.entities.Message;
import com.messaging.messagingbackend.entities.User;
import com.messaging.messagingbackend.repositories.ChannelRepository;
import com.messaging.messagingbackend.repositories.MessageRepository;
import com.messaging.messagingbackend.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public List<MessageBroadcast> getMessagesForChannel(Long channelId) {
        if (!channelRepository.existsById(channelId)) {
            throw new RuntimeException("Channel not found");
        }

        List<Message> messages = messageRepository.findByChannelIdOrderByCreatedAtAsc(channelId);

        // Get all unique sender IDs
        List<Long> senderIds = messages.stream()
                .map(Message::getSenderId)
                .distinct()
                .collect(Collectors.toList());

        // Fetch all users in one query
        Map<Long, User> userMap = userRepository.findAllById(senderIds).stream()
                .collect(Collectors.toMap(User::getId, user -> user));

        // Convert to MessageBroadcast with sender info
        return messages.stream()
                .map(message -> {
                    User sender = userMap.get(message.getSenderId());
                    return new MessageBroadcast(
                            message.getId(),
                            message.getChannelId(),
                            message.getContent(),
                            message.getCreatedAt(),
                            message.getSenderId(),
                            sender != null ? sender.getFirstName() : "Unknown",
                            sender != null ? sender.getLastName() : "User",
                            sender != null ? sender.getEmail() : ""
                    );
                })
                .collect(Collectors.toList());
    }

    public MessageBroadcast createMessage(Long channelId, CreateMessageRequest request, User currentUser) {
        if (!channelRepository.existsById(channelId)) {
            throw new RuntimeException("Channel not found");
        }

        Message message = new Message();
        message.setChannelId(channelId);
        message.setSenderId(currentUser.getId());
        message.setContent(request.getContent());

        Message savedMessage = messageRepository.save(message);

        // Create the broadcast DTO with sender info
        MessageBroadcast broadcast = new MessageBroadcast(
                savedMessage.getId(),
                savedMessage.getChannelId(),
                savedMessage.getContent(),
                savedMessage.getCreatedAt(),
                currentUser.getId(),
                currentUser.getFirstName(),
                currentUser.getLastName(),
                currentUser.getEmail()
        );

        // Broadcast to WebSocket subscribers
        messagingTemplate.convertAndSend("/topic/channel/" + channelId, broadcast);

        return broadcast;
    }
}