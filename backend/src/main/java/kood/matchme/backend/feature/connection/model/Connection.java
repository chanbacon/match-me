package kood.matchme.backend.feature.connection.model;

import java.time.Instant;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import kood.matchme.backend.feature.user.model.User;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = { "smaller_id", "bigger_id" }))
@Getter
@Setter
@RequiredArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Connection {
  @Setter(AccessLevel.PROTECTED)
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String id;

  @Getter(AccessLevel.PROTECTED)
  @Setter(AccessLevel.PROTECTED)
  @NonNull
  @NotNull
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "smaller_id", nullable = false)
  private User smallerId;

  @Getter(AccessLevel.PROTECTED)
  @Setter(AccessLevel.PROTECTED)
  @NonNull
  @NotNull
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "bigger_id", nullable = false)
  private User biggerId;

  @NotNull
  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ConnectionStatus status = ConnectionStatus.Pending;

  @Getter(AccessLevel.PROTECTED)
  @Setter(AccessLevel.PROTECTED)
  @NonNull
  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ConnectionInitiator initiatedBy;

  @NotNull
  @Column(nullable = false)
  private Instant initiatedAt;
  private Instant acceptedAt;
  private Instant rejectedAt;

  @PrePersist
  protected void onPrePersist() {
    this.initiatedAt = Instant.now();
  }

  public User getInitiator() {
    if (initiatedBy == ConnectionInitiator.Smaller) {
      return smallerId;
    } else {
      return biggerId;
    }
  }

  public User getReceiver() {
    if (initiatedBy == ConnectionInitiator.Smaller) {
      return biggerId;
    } else {
      return smallerId;
    }
  }

}
