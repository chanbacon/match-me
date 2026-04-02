package kood.matchme.backend.infrastructure.adapter.persistence.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "accounts", uniqueConstraints = {
    @UniqueConstraint(columnNames = "email")
})
@Getter
@Setter
public class AccountEntity implements JpaEntity {
  @Id
  private UUID id;

  @Column(unique = true, nullable = false)
  private String email;

  @Column(nullable = false)
  private String passwordHash;

  @NotNull
  @Column(nullable = false)
  private Instant createdAt;
  private Instant deletedAt;

  @OneToOne(mappedBy = "account", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private UserEntity user;

  public UUID getUserId() {
    return user == null ? null : user.getId();
  }

}
