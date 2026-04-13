package kood.matchme.backend.infrastructure.websocket;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import kood.matchme.backend.infrastructure.websocket.payload.PresenseEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class PresenceEventListener {

  private final SimpMessagingTemplate messagingTemplate;

  private final static String PRESENCE_ENDPOINT = "/topic/presence";

  @EventListener
  public void handleConnect(SessionConnectedEvent event) {
    var principal = event.getUser();
    if (principal == null)
      return;

    String userId = principal.getName();
    log.debug("User connected: {}", userId);

    messagingTemplate.convertAndSend(
        PRESENCE_ENDPOINT,
        PresenseEvent.online(userId));
  }

  @EventListener
  public void handleDisconnect(SessionDisconnectEvent event) {
    var principal = event.getUser();
    if (principal == null)
      return;

    String userId = principal.getName();
    log.debug("User disconnected: {}", userId);

    messagingTemplate.convertAndSend(
        PRESENCE_ENDPOINT,
        PresenseEvent.offline(userId));
  }
}
