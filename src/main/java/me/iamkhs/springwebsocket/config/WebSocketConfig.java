package me.iamkhs.springwebsocket.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {


    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic", "/queue"); // <-- Outgoing messages from server to clients
        config.setApplicationDestinationPrefixes("/app"); // <-- Incoming messages from clients to server
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws") // for raw WebSocket clients like Postman
                .setAllowedOriginPatterns("*");

        registry.addEndpoint("/ws") // for fallback clients like browsers with SockJS
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}
