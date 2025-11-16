package com.messaging.messagingbackend.service;

import com.messaging.messagingbackend.dto.CreateChannelRequest;
import com.messaging.messagingbackend.entities.Channel;
import com.messaging.messagingbackend.repositories.ChannelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChannelService {

    private final ChannelRepository channelRepository;

    public List<Channel> getAllChannels() {
        return channelRepository.findAll();
    }

    public Channel createChannel(CreateChannelRequest request) {
        if (channelRepository.existsByName(request.getName())) {
            throw new RuntimeException("Channel with name '" + request.getName() + "' already exists");
        }

        Channel channel = new Channel();
        channel.setName(request.getName());
        channel.setType("PUBLIC");

        return channelRepository.save(channel);
    }
}