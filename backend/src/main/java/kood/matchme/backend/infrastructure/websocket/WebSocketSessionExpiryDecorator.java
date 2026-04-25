package kood.matchme.backend.infrastructure.websocket;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.WebSocketHandlerDecorator;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class WebSocketSessionExpiryDecorator extends WebSocketHandlerDecorator {

  private final WsSessionRegistry registry;

  public WebSocketSessionExpiryDecorator(WebSocketHandler delegate, WsSessionRegistry registry) {
    super(delegate);
    this.registry = registry;
  }

  @Override
  public void afterConnectionEstablished(WebSocketSession session) throws Exception {
    registry.register(session);
    super.afterConnectionEstablished(session);
  }

  @Override
  public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
    registry.unregister(session.getId());
    super.afterConnectionClosed(session, status);
  }

}
