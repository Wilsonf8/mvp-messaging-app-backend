package com.messaging.messagingbackend.security;

import com.messaging.messagingbackend.entities.User;
import com.messaging.messagingbackend.repositories.UserRepository;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class WebSocketAuthChannelInterceptor implements ChannelInterceptor {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    public WebSocketAuthChannelInterceptor(JwtUtil jwtUtil, UserRepository userRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        // Only authenticate on CONNECT (when client first connects)
        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            // Get the Authorization header from STOMP headers
            String authHeader = accessor.getFirstNativeHeader("Authorization");

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);

                try {
                    // Extract email from token
                    String email = jwtUtil.extractUsername(token);

                    // Find the user
                    User user = userRepository.findByEmail(email)
                            .orElseThrow(() -> new RuntimeException("User not found"));

                    // Validate the token
                    if (jwtUtil.validateToken(token, email)) {
                        // Create authentication token with user's role
                        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                                user,
                                null,
                                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
                        );

                        // Set the user for this WebSocket session
                        accessor.setUser(auth);
                    } else {
                        throw new RuntimeException("Invalid token");
                    }
                } catch (Exception e) {
                    throw new RuntimeException("WebSocket authentication failed: " + e.getMessage());
                }
            } else {
                throw new RuntimeException("Missing or invalid Authorization header");
            }
        }

        return message;
    }
}