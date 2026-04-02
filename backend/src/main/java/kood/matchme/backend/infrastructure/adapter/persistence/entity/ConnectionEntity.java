package kood.matchme.backend.infrastructure.adapter.persistence.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;
import lombok.AccessLevel;

import kood.matchme.backend.domain.model.enums.*;

@Entity
@Table(name = "connections", uniqueConstraints = {
    @UniqueConstraint(columnNames = { "smaller_id", "bigger_id" })
})
@Getter
@Setter
public class ConnectionEntity implements JpaEntity {
  @Id
  private UUID id;

  @Getter(AccessLevel.PROTECTED)
  @Setter(AccessLevel.PROTECTED)
  @NotNull
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "smaller_id", nullable = false)
  private UserEntity smallerId;

  @Getter(AccessLevel.PROTECTED)
  @Setter(AccessLevel.PROTECTED)
  @NotNull
  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "bigger_id", nullable = false)
  private UserEntity biggerId;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ConnectionStatus status = ConnectionStatus.Pending;

  @Getter(AccessLevel.PROTECTED)
  @Setter(AccessLevel.PROTECTED)
  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ConnectionInitiator initiatedBy = ConnectionInitiator.Smaller;

  @NotNull
  @Column(nullable = false)
  private Instant initiatedAt;
  private Instant acceptedAt;
  private Instant rejectedAt;

  @PrePersist
  protected void onPrePersist() {
    this.initiatedAt = Instant.now();
  }

  public UserEntity getInitiator() {
    if (initiatedBy == ConnectionInitiator.Smaller) {
      return smallerId;
    } else {
      return biggerId;
    }
  }

  public UserEntity getReceiver() {
    if (initiatedBy == ConnectionInitiator.Smaller) {
      return biggerId;
    } else {
      return smallerId;
    }
  }

  public ConnectionEntity setInitiator(UserEntity user) {
    if (initiatedBy == ConnectionInitiator.Smaller) {
      smallerId = user;
    } else {
      biggerId = user;
    }
    rearrangeIds();
    return this;
  }

  public ConnectionEntity setReceiver(UserEntity user) {
    if (initiatedBy == ConnectionInitiator.Smaller) {
      biggerId = user;
    } else {
      smallerId = user;
    }
    rearrangeIds();
    return this;
  }

  private void rearrangeIds() {
    var smallerIdStr = smallerId == null ? "" : smallerId.getId().toString();
    var biggerIdStr = biggerId == null ? "" : biggerId.getId().toString();
    if (smallerIdStr.compareTo(biggerIdStr) > 0) {
      var tmp = smallerId;
      smallerId = biggerId;
      biggerId = tmp;
      initiatedBy = switch (initiatedBy) {
        case Bigger -> ConnectionInitiator.Smaller;
        case Smaller -> ConnectionInitiator.Bigger;
      };
    }
  }

}
