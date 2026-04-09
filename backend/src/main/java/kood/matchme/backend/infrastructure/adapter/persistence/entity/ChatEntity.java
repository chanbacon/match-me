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

  public void setParticipants(UserEntity first, UserEntity second) {
    if (first.getId().compareTo(second.getId()) > 0) {
      smallerUser = second;
      biggerUser = first;
    } else {
      smallerUser = first;
      biggerUser = second;
    }
  }

  public List<UserEntity> getParticipants() {
    return List.of(smallerUser, biggerUser);
  }
}
