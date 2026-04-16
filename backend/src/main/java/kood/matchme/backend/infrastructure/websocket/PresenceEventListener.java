package kood.matchme.backend.infrastructure.websocket;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import kood.matchme.backend.application.port.in.connection.FriendsQueryUseCase;
import kood.matchme.backend.application.port.in.recommendation.RecommendationQueryUseCase;
import kood.matchme.backend.application.port.out.PresencePort;
import kood.matchme.backend.domain.model.MatchResult;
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
  private final RecommendationQueryUseCase recommendationQueryUseCase;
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

    var relatedUsersOnline = getRelatedUsersOnline(userId).parallelStream()
        .map(Id::toString)
        .toList();

    // notify logged in user about friends online
    messagingTemplate.convertAndSendToUser(
        userId.toString(),
        PRESENCE_USER_ENDPOINT,
        PresenseEvent.online(relatedUsersOnline));

    // notify friends about logged in user
    var list = List.of(userId.toString());
    relatedUsersOnline.forEach(id -> messagingTemplate.convertAndSendToUser(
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

    var relatedUsersOnline = getRelatedUsersOnline(userId).parallelStream()
        .map(Id::toString)
        .toList();

    // notify friends about logged out user
    var list = List.of(userId.toString());
    relatedUsersOnline.forEach(id -> messagingTemplate.convertAndSendToUser(
        id,
        PRESENCE_USER_ENDPOINT,
        PresenseEvent.online(list)));
  }

  private List<Id<User>> getRelatedUsersOnline(Id<User> userId) {
    var recommendedUsers = recommendationQueryUseCase.get(userId).stream()
        .map(MatchResult::userId);
    var connectedUsers = friendsQueryUseCase.all(userId).parallelStream()
        .map(c -> c.initiatorId().equals(userId) ? c.receiverId() : c.initiatorId());
    return Stream.concat(recommendedUsers, connectedUsers)
        .filter(onlineUsers::contains)
        .toList();
  }

  @Override
  public void notifyOther(Id<User> whoToNotify, Id<User> aboutWhosePresence) {
    messagingTemplate.convertAndSendToUser(
        whoToNotify.toString(),
        PRESENCE_USER_ENDPOINT,
        PresenseEvent.online(List.of(aboutWhosePresence.toString())));
  }
}
