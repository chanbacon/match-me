package kood.matchme.backend.infrastructure.websocket;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class WsSessionRegistry {

  private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
  private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

  public void register(WebSocketSession session) {
    sessions.put(session.getId(), session);
  }

  public void unregister(String sessionId) {
    sessions.remove(sessionId);
  }

  public void scheduleExpiry(String sessionId, Instant expiry) {
    var delay = Duration.between(Instant.now(), expiry);
    scheduler.schedule(() -> {
      WebSocketSession session = sessions.get(sessionId);
      if (session != null && session.isOpen()) {
        try {
          session.close(CloseStatus.POLICY_VIOLATION);
        } catch (IOException e) {
          log.warn("Failed to close {}", sessionId);
        }
      }
    }, delay.getSeconds(), TimeUnit.SECONDS);
  }
}
