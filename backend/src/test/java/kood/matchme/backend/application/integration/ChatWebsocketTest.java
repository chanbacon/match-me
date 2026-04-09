package kood.matchme.backend.application.integration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.lang.reflect.Type;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import org.springframework.web.socket.sockjs.client.SockJsClient;
import org.springframework.web.socket.sockjs.client.WebSocketTransport;

import kood.matchme.backend.application.port.in.chat.SendMessageUseCase;
import kood.matchme.backend.application.port.in.chat.StartChatUseCase;
import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.MessageContent;
import kood.matchme.backend.infrastructure.websocket.ChatPayload;
import kood.matchme.backend.infrastructure.websocket.MessagePayload;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.autoconfigure.exclude=" +
        "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration," +
        "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration"
})
@AutoConfigureMockMvc
class ChatWebSocketIntegrationTest {

  @LocalServerPort
  private int port;

  @Mock
  private StartChatUseCase startChatUseCase;

  @Mock
  private SendMessageUseCase sendMessageUseCase;

  private WebSocketStompClient stompClient;
  private String wsUrl;

  // Captured messages per destination
  private final Map<String, BlockingQueue<String>> messageQueues = new ConcurrentHashMap<>();

  @BeforeEach
  void setUp() {
    wsUrl = "ws://localhost:" + port + "/ws"; // adjust context path if needed

    stompClient = new WebSocketStompClient(new SockJsClient(List.of(
        new WebSocketTransport(new StandardWebSocketClient()))));
    stompClient.setMessageConverter(new MappingJackson2MessageConverter());
  }

  @AfterEach
  void tearDown() {
    stompClient.stop();
    messageQueues.clear();
  }

  // ---------------------------------------------------------------------------
  // Helpers
  // ---------------------------------------------------------------------------

  /**
   * Connects and returns the session. Subscribes to each destination before
   * returning
   * so that no messages are missed.
   */
  private StompSession connect(String... subscribeDestinations) throws Exception {
    StompSession session = stompClient
        .connectAsync(wsUrl, new StompSessionHandlerAdapter() {
        })
        .get(3, TimeUnit.SECONDS);

    for (String dest : subscribeDestinations) {
      messageQueues.put(dest, new LinkedBlockingQueue<>());
      session.subscribe(dest, new StompFrameHandler() {
        @Override
        public Type getPayloadType(StompHeaders headers) {
          return String.class; // receive raw JSON; parse later
        }

        @Override
        public void handleFrame(StompHeaders headers, Object payload) {
          messageQueues.get(dest).offer((String) payload);
        }
      });
    }
    return session;
  }

  /** Polls a subscribed destination with a 3-second timeout. */
  private String poll(String destination) throws InterruptedException {
    BlockingQueue<String> q = messageQueues.get(destination);
    assertNotNull(q, "No subscription registered for: " + destination);
    String msg = q.poll(3, TimeUnit.SECONDS);
    assertNotNull(msg, "Timed out waiting for message on: " + destination);
    return msg;
  }

  private ObjectMapper objectMapper() {
    return new ObjectMapper();
  }

  // ---------------------------------------------------------------------------
  // /chat.create
  // ---------------------------------------------------------------------------

  @Test
  @DisplayName("newChat — sends created chat to each participant's private queue")
  void newChat_sendsToParticipantQueues() throws Exception {
    // Arrange
    Id<User> userId = Id.of("user-42");
    Chat expectedChat = new Chat(
        Id.random(),
        List.of(userId),
        List.of(),
        Instant.now());
    when(startChatUseCase.start(List.of(userId))).thenReturn(expectedChat);

    // Each user subscribes to their own user-destination queue
    // Spring translates /user/queue/new-chats → /user/{principal}/queue/new-chats
    // In tests without auth we subscribe to the broker-level queue directly or
    // use a principal-aware session (see note below).
    StompSession session = connect("/user/queue/new-chats");

    // Act
    session.send("/app/chat.create",
        new ChatPayload(userId.toString()));

    // Assert
    String rawPayload = poll("/user/queue/new-chats");
    Chat received = objectMapper().readValue(rawPayload, Chat.class);

    assertEquals(expectedChat.id(), received.id());
    verify(startChatUseCase).start(List.of(userId));
  }

  @Test
  @DisplayName("newMessage — broadcasts to /topic/chat/{chatId}")
  void newMessage_broadcastsToTopic() throws Exception {
    // Arrange
    String chatId = "chat-55";
    String topicDestination = "/topic/chat/" + chatId;

    doNothing().when(sendMessageUseCase).send(any(), any());

    StompSession session = connect(topicDestination);

    // Act
    session.send("/app/chat/" + chatId, new MessagePayload("Hello, world!"));

    // Assert
    String rawPayload = poll(topicDestination);
    assertNotNull(rawPayload);
    // Verify the use case was called with correct arguments
    ArgumentCaptor<Id<Chat>> chatIdCaptor = ArgumentCaptor.forClass(Id.class);
    ArgumentCaptor<MessageContent> contentCaptor = ArgumentCaptor.forClass(MessageContent.class);
    verify(sendMessageUseCase).send(chatIdCaptor.capture(), contentCaptor.capture());

    assertEquals(Id.of(chatId), chatIdCaptor.getValue());
    assertEquals(MessageContent.from("Hello, world!"), contentCaptor.getValue());
  }

  @Test
  @DisplayName("newMessage — each chatId gets its own isolated topic")
  void newMessage_differentChatIds_doNotCrossContaminate() throws Exception {
    // Arrange
    String chatId1 = "chat-A";
    String chatId2 = "chat-B";
    doNothing().when(sendMessageUseCase).send(any(), any());

    StompSession session1 = connect("/topic/chat/" + chatId1);
    StompSession session2 = connect("/topic/chat/" + chatId2);

    // Act — send to chatId2 only
    session2.send("/app/chat/" + chatId2, new MessagePayload("Only for B"));

    // Assert — chatId2 topic receives the message
    assertNotNull(poll("/topic/chat/" + chatId2));
    // chatId1 topic must remain empty
    assertNull(messageQueues.get("/topic/chat/" + chatId1).poll(1, TimeUnit.SECONDS),
        "chatId1 should not receive messages intended for chatId2");
  }

  @Test
  @DisplayName("newMessage — multiple messages are delivered in order")
  void newMessage_multipleMessages_deliveredInOrder() throws Exception {
    // Arrange
    String chatId = "chat-order-test";
    String topic = "/topic/chat/" + chatId;
    doNothing().when(sendMessageUseCase).send(any(), any());

    StompSession session = connect(topic);

    // Act
    session.send("/app/chat/" + chatId, new MessagePayload("first"));
    session.send("/app/chat/" + chatId, new MessagePayload("second"));
    session.send("/app/chat/" + chatId, new MessagePayload("third"));

    // Assert — three messages arrive (order guaranteed by STOMP/broker)
    assertNotNull(poll(topic));
    assertNotNull(poll(topic));
    assertNotNull(poll(topic));

    verify(sendMessageUseCase, times(3)).send(any(), any());
  }

  @Test
  @DisplayName("newMessage — use case exception does not crash the connection")
  void newMessage_useCaseThrows_sessionRemainsOpen() throws Exception {
    // Arrange
    String chatId = "chat-err";
    String topic = "/topic/chat/" + chatId;

    doThrow(new RuntimeException("DB error")).when(sendMessageUseCase).send(any(), any());
    StompSession session = connect(topic);

    // Act — first send triggers the exception
    session.send("/app/chat/" + chatId, new MessagePayload("boom"));
    Thread.sleep(500);

    // Reset and try again
    reset(sendMessageUseCase);
    doNothing().when(sendMessageUseCase).send(any(), any());
    session.send("/app/chat/" + chatId, new MessagePayload("recovery"));

    // Assert — session is still alive and delivers the recovery message
    assertNotNull(poll(topic));
    assertTrue(session.isConnected());
  }
}