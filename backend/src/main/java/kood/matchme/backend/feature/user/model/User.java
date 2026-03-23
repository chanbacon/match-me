package kood.matchme.backend.feature.user.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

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
  private String id;

  @NonNull
  @Column(unique = true, nullable = false)
  private String email;

  @NonNull
  @Column(nullable = false)
  private String passwordHash;

  private String name;
  private String profilePictureUrl = "/images/default.jpg";

  @NotNull
  @Column(nullable = false)
  private Instant createdAt;
  private Instant deletedAt;

  @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private Profile profile;

  @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private Bio bio;

  @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private Preference preference;

  @Getter(AccessLevel.PROTECTED)
  @Setter(AccessLevel.PROTECTED)
  @OneToMany(mappedBy = "smallerId", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private List<Connection> connectionsAsSmallerId = new ArrayList<>();

  @Getter(AccessLevel.PROTECTED)
  @Setter(AccessLevel.PROTECTED)
  @OneToMany(mappedBy = "biggerId", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private List<Connection> connectionsAsBiggerId = new ArrayList<>();

  public List<Connection> getConnections() {
    return Stream.concat(connectionsAsSmallerId.stream(), connectionsAsBiggerId.stream()).toList();
  }

  @PrePersist
  protected void onPrePersist() {
    createdAt = Instant.now();
  }

}
