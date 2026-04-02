package kood.matchme.backend.infrastructure.adapter.persistence.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

import kood.matchme.backend.domain.model.enums.*;

@Entity
@Table(name = "preferences")
@Getter
@Setter
public class PreferenceEntity implements JpaEntity {
  @Id
  private UUID id;

  @NotNull
  @Column(nullable = false)
  private Integer radius;

  @NotNull
  @Column(nullable = false)
  private Integer talkativeLevel;

  @NotNull
  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  private Role role;

  @NotNull
  @ElementCollection(targetClass = Gender.class)
  @CollectionTable(name = "preference_genders", joinColumns = @JoinColumn(name = "preference_id", nullable = false))
  @Column(name = "genders", nullable = false)
  @Enumerated(EnumType.STRING)
  private List<Gender> genders = new ArrayList<>();

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(nullable = false)
  private UserEntity user;

  public UUID getUserId() {
    return user.getId();
  }

}
