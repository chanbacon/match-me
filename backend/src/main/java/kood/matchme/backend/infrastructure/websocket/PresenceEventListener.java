package kood.matchme.backend.infrastructure.websocket;

import java.security.Principal;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import kood.matchme.backend.infrastructure.websocket.payload.PresenceStatus;
import kood.matchme.backend.infrastructure.websocket.payload.PresenceSubscriptionRequest;
import kood.matchme.backend.infrastructure.websocket.payload.PresenceSubscriptionResponse;
import kood.matchme.backend.infrastructure.websocket.payload.PresenseEvent;

@Slf4j
@Controller
@RequiredArgsConstructor
public class PresenceEventListener {

  private record Watcher(String id) {
  }

  private record Subject(String id) {
  }

  private final static String PRESENCE_USER_ENDPOINT = "/queue/presence";

  private final SimpMessagingTemplate messagingTemplate;

  /**
   * <ul>
   * <li>Key: A user that wants to listen to other users' presence</li>
   * <li>Value: A set of users which presence is being watched by Key user</li>
   * </ul>
   * Reciprocal to {@link PresenceEventListener#watchersBySubject}
   */
  private final Map<Watcher, Set<Subject>> subjectsByWatcher = new ConcurrentHashMap<>();

  /**
   * <ul>
   * <li>Key: A user which presence is being watched by other users</li>
   * <li>Value: A set of user who watch the Key user's presence</li>
   * </ul>
   * Reciprocal to {@link PresenceEventListener#subjectsByWatcher}
   */
  private final Map<Subject, Set<Watcher>> watchersBySubject = new ConcurrentHashMap<>();

  /**
   * Set of all users who are connected to the websocket
   */
  private final Set<String> onlineUsers = ConcurrentHashMap.newKeySet();

  @MessageMapping("/presence/subscribe")
  public void subscribe(
      @Payload PresenceSubscriptionRequest payload,
      Principal principal) {
    if (principal == null)
      return;

    var userId = principal.getName();
    var online = payload.userIds().stream()
        .filter(onlineUsers::contains)
        .toList();

    messagingTemplate.convertAndSendToUser(
        userId,
        PRESENCE_USER_ENDPOINT,
        new PresenceSubscriptionResponse(online));

    var watcher = new Watcher(userId);
    var subjects = payload.userIds().stream()
        .map(Subject::new)
        .collect(Collectors.toSet());

    // add all users to caller's subscription list
    getSubjectsOf(watcher).addAll(subjects);

    // for each user, add caller to their subscribers list
    subjects.forEach(subject -> getWatchersOf(subject).add(watcher));
  }

  @EventListener
  public void handleConnect(SessionConnectedEvent event) {
    var principal = event.getUser();
    if (principal == null)
      return;

    var userId = principal.getName();
    onlineUsers.add(userId);
    emitPresence(userId, PresenceStatus.ONLINE);
  }

  @EventListener
  public void handleDisconnect(SessionDisconnectEvent event) {
    var principal = event.getUser();
    if (principal == null)
      return;

    var userId = principal.getName();
    onlineUsers.remove(userId);
    emitPresence(userId, PresenceStatus.OFFLINE);

    var watcher = new Watcher(userId);
    getSubjectsOf(watcher)
        .forEach(subject -> getWatchersOf(subject).remove(watcher));
    subjectsByWatcher.remove(watcher);
  }

  private Set<Subject> getSubjectsOf(Watcher watcher) {
    return subjectsByWatcher.computeIfAbsent(watcher, k -> ConcurrentHashMap.newKeySet());
  }

  private Set<Watcher> getWatchersOf(Subject subject) {
    return watchersBySubject.computeIfAbsent(subject, k -> ConcurrentHashMap.newKeySet());
  }

  private void emitPresence(String userId, PresenceStatus status) {
    getWatchersOf(new Subject(userId)).stream()
        .forEach(watcher -> messagingTemplate.convertAndSendToUser(
            watcher.id(),
            PRESENCE_USER_ENDPOINT,
            PresenseEvent.of(userId, status)));
  }
}
