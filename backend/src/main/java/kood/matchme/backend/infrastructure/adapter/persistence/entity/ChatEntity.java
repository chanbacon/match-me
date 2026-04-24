package kood.matchme.backend.infrastructure.adapter.persistence.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
@Table(name = "chats", uniqueConstraints = {
    @UniqueConstraint(columnNames = { "smaller_user_id", "bigger_user_id" })
})
@Getter
@Setter
public class ChatEntity implements JpaEntity {
  @Id
  private UUID id;

  @OneToMany(mappedBy = "chat", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
  private List<MessageEntity> messages = new ArrayList<>();

  @Getter(AccessLevel.PROTECTED)
  @Setter(AccessLevel.PROTECTED)
  @NotNull
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "smaller_user_id", nullable = false)
  private UserEntity smallerUser;

  @Getter(AccessLevel.PROTECTED)
  @Setter(AccessLevel.PROTECTED)
  @NotNull
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "bigger_user_id", nullable = false)
  private UserEntity biggerUser;

  @NotNull
  @Column(nullable = false)
  private Instant createdAt;

  @Getter(AccessLevel.PROTECTED)
  @Setter(AccessLevel.PROTECTED)
  @NotNull
  @Column(nullable = false)
  private boolean smallerUserhasUnread;

  @Getter(AccessLevel.PROTECTED)
  @Setter(AccessLevel.PROTECTED)
  @NotNull
  @Column(nullable = false)
  private boolean biggerUserhasUnread;

  public ChatEntity setParticipants(List<UserEntity> users) {
    var first = users.get(0);
    var second = users.get(1);
    var firstId = first.getId().toString();
    var secondId = second.getId().toString();
    if (firstId.compareTo(secondId) > 0) {
      smallerUser = second;
      biggerUser = first;
    } else {
      smallerUser = first;
      biggerUser = second;
    }
    return this;
  }

  public List<UserEntity> getParticipants() {
    return List.of(smallerUser, biggerUser);
  }

  public ChatEntity setHasUnread(List<UserEntity> usersWithUnreadChat) {
    var uuids = usersWithUnreadChat.stream().map(UserEntity::getId).toList();
    smallerUserhasUnread = uuids.contains(smallerUser.getId());
    biggerUserhasUnread = uuids.contains(biggerUser.getId());
    return this;
  }

  public List<UserEntity> getHasUnread() {
    var list = new ArrayList<UserEntity>();
    if (smallerUserhasUnread)
      list.add(smallerUser);
    if (biggerUserhasUnread)
      list.add(biggerUser);
    return list;
  }
}
