package kood.matchme.backend.infrastructure.websocket;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import kood.matchme.backend.application.port.in.connection.FriendsQueryUseCase;
import kood.matchme.backend.application.port.out.PresencePort;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.websocket.payload.PresenseEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class PresenceEventListener implements PresencePort {

  private final FriendsQueryUseCase friendsQueryUseCase;
  private final SimpMessagingTemplate messagingTemplate;

  private final Set<Id<User>> onlineUsers = ConcurrentHashMap.newKeySet();

  private final static String PRESENCE_USER_ENDPOINT = "/queue/presence";

  @EventListener
  public void handleConnect(SessionConnectedEvent event) {
    var principal = event.getUser();
    if (principal == null)
      return;

    var userId = Id.<User>of(principal.getName());
    onlineUsers.add(userId);

    var friendsOnline = getFriendsOnline(userId).parallelStream()
        .map(Id::toString)
        .toList();

    // notify logged in user about friends online
    messagingTemplate.convertAndSendToUser(
        userId.toString(),
        PRESENCE_USER_ENDPOINT,
        PresenseEvent.online(friendsOnline));

    // notify friends about logged in user
    var list = List.of(userId.toString());
    friendsOnline.forEach(id -> messagingTemplate.convertAndSendToUser(
        id,
        PRESENCE_USER_ENDPOINT,
        PresenseEvent.online(list)));
  }

  @EventListener
  public void handleDisconnect(SessionDisconnectEvent event) {
    var principal = event.getUser();
    if (principal == null)
      return;

    var userId = Id.<User>of(principal.getName());
    onlineUsers.remove(userId);

    var friendsOnline = getFriendsOnline(userId).parallelStream()
        .map(Id::toString)
        .toList();

    // notify friends about logged out user
    var list = List.of(userId.toString());
    friendsOnline.forEach(id -> messagingTemplate.convertAndSendToUser(
        id,
        PRESENCE_USER_ENDPOINT,
        PresenseEvent.online(list)));
  }

  private List<Id<User>> getFriendsOnline(Id<User> userId) {
    return friendsQueryUseCase.all(userId).parallelStream()
        .map(c -> c.initiatorId().equals(userId) ? c.receiverId() : c.initiatorId())
        .filter(onlineUsers::contains)
        .toList();
  }

  @Override
  public void notifyFriend(Id<User> initiatorId, Id<User> acceptorId) {
    messagingTemplate.convertAndSendToUser(
        initiatorId.toString(),
        PRESENCE_USER_ENDPOINT,
        PresenseEvent.online(List.of(acceptorId.toString())));
  }
}
