package kood.matchme.backend.feature.preference.model;

import jakarta.persistence.*;
import lombok.*;

import kood.matchme.backend.feature.bio.model.*;
import kood.matchme.backend.feature.user.model.User;

@Entity
@Getter
@Setter
@RequiredArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Preference {
  @Setter(AccessLevel.PROTECTED)
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  String id;

  @Enumerated(EnumType.STRING)
  Gender gender;

  @Enumerated(EnumType.STRING)
  Role role;

  Integer radius;

  @Enumerated(EnumType.STRING)
  TravelPattern travelPattern;

  @Enumerated(EnumType.STRING)
  MusicGenre musicGenre;

  Integer talkativeLevel;

  @NonNull
  @OneToOne(fetch = FetchType.LAZY, optional = false)
  User user;
}
