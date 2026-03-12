package kood.matchme.backend.feature.user.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import kood.matchme.backend.feature.bio.model.Bio;
import kood.matchme.backend.feature.connection.model.Connection;
import kood.matchme.backend.feature.preference.model.Preference;
import kood.matchme.backend.feature.profile.model.Profile;

@Entity
@Table(name = "users", uniqueConstraints = {
    @UniqueConstraint(columnNames = "email")
})
@Getter
@Setter
@RequiredArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {
  @Setter(AccessLevel.PROTECTED)
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  String id;

  @NonNull
  @Column(unique = true, nullable = false)
  String email;

  @NonNull
  @Column(nullable = false)
  String passwordHash;

  String name;
  String profilePictureUrl = "/images/default.jpg";

  @NotNull
  @Column(nullable = false)
  Instant createdAt;
  Instant deletedAt;

  @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  Profile profile;

  @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  Bio bio;

  @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  Preference preference;

  // TODO think about it
  @Setter(AccessLevel.PROTECTED)
  @OneToMany(mappedBy = "user1", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  List<Connection> connections1 = new ArrayList<>();

  // TODO think about it
  @Setter(AccessLevel.PROTECTED)
  @OneToMany(mappedBy = "user2", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  List<Connection> connections2 = new ArrayList<>();

  @PrePersist
  protected void onPrePersist() {
    createdAt = Instant.now();
  }

}
