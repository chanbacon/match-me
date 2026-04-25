package kood.matchme.backend.infrastructure.websocket;

import java.security.Principal;
import java.util.ArrayList;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.JwtException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import kood.matchme.backend.application.port.out.auth.JwtPort;

/**
 * STOMP channel interceptor that validates JWT on CONNECT frames.
 * Extracts the token from the {@code Authorization} STOMP header and sets
 * a {@link Principal} so that Spring can route user-specific destinations
 * like {@code /user/queue/messages}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketAuthChannelInterceptor implements ChannelInterceptor {

  private final JwtPort jwtPort;
  private final WsSessionRegistry registry;

  @Override
  public Message<?> preSend(Message<?> message, MessageChannel channel) {
    var accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

    if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
      String authHeader = accessor.getFirstNativeHeader("Authorization");

      if (authHeader != null && authHeader.startsWith("Bearer ")) {
        String token = authHeader.substring(7);
        try {
          var userId = jwtPort.extractSubject(token);
          var expiresAt = jwtPort.extractExpiration(token);
          if (userId != null) {
            Principal principal = new UsernamePasswordAuthenticationToken(
                userId, null, new ArrayList<>());
            accessor.setUser(principal);
            registry.scheduleExpiry(accessor.getSessionId(), expiresAt);
            log.debug("WebSocket authenticated user: {}", userId);
          }
        } catch (JwtException e) {
          log.warn("Invalid JWT in WebSocket CONNECT: {}", e.getMessage());
        }
      }
    }

    return message;
  }
}
