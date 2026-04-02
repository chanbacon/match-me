package kood.matchme.backend.infrastructure.adapter.persistence.entity;

import java.util.UUID;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "profiles")
@Getter
@Setter
public class ProfileEntity implements JpaEntity {
  @Id
  private UUID id;

  @NotNull
  @Column(nullable = false)
  private String aboutMe;

  @NotNull
  @OneToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false)
  private UserEntity user;

  public UUID getUserId() {
    return user.getId();
  }

}
