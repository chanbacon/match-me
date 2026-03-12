package kood.matchme.backend.feature.connection.model;

import java.time.Instant;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import kood.matchme.backend.feature.user.model.User;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = { "user1_id", "user2_id" }))
@Getter
@Setter
@RequiredArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Connection {
  @Setter(AccessLevel.PROTECTED)
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  String id;

  // smaller id
  @NonNull
  @NotNull
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false)
  User user1;

  // bigger id
  @NonNull
  @NotNull
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false)
  User user2;

  @NotNull
  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  ConnectionStatus status = ConnectionStatus.Pending;

  @NonNull
  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  ConnectionInitiator initiator;

  @NotNull
  @Column(nullable = false)
  Instant initiatedAt;
  Instant acceptedAt;
  Instant removedAt;

  @PrePersist
  protected void onPrePersist() {
    this.initiatedAt = Instant.now();
  }
}
