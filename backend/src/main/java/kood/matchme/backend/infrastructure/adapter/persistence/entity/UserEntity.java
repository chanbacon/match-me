package kood.matchme.backend.infrastructure.adapter.persistence.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;
import lombok.AccessLevel;

@Entity
@Table(name = "users")
@Getter
@Setter
public class UserEntity implements JpaEntity {
  @Id
  private UUID id;

  @NotNull
  @OneToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false)
  private AccountEntity account;

  private String name;
  private String profilePictureUri;

  @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private ProfileEntity profile;

  @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private BioEntity bio;

  @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private PreferenceEntity preference;

  @Getter(AccessLevel.PROTECTED)
  @Setter(AccessLevel.PROTECTED)
  @OneToMany(mappedBy = "smallerId", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private List<ConnectionEntity> connectionsAsSmallerId = new ArrayList<>();

  @Getter(AccessLevel.PROTECTED)
  @Setter(AccessLevel.PROTECTED)
  @OneToMany(mappedBy = "biggerId", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private List<ConnectionEntity> connectionsAsBiggerId = new ArrayList<>();

  @Getter(AccessLevel.PROTECTED)
  @Setter(AccessLevel.PROTECTED)
  @OneToMany(mappedBy = "smallerUser", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private List<ChatEntity> chatsAsSmallerId = new ArrayList<>();

  @Getter(AccessLevel.PROTECTED)
  @Setter(AccessLevel.PROTECTED)
  @OneToMany(mappedBy = "biggerUser", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private List<ChatEntity> chatsAsBiggerId = new ArrayList<>();

  public List<ConnectionEntity> getConnections() {
    return Stream.concat(connectionsAsSmallerId.stream(), connectionsAsBiggerId.stream()).toList();
  }

  public List<ChatEntity> getChats() {
    return Stream.concat(chatsAsSmallerId.stream(), chatsAsBiggerId.stream()).toList();
  }

  public UUID getAccountId() {
    return account == null ? null : account.getId();
  }

  public UUID getBioId() {
    return bio == null ? null : bio.getId();
  }

  public UUID getPreferenceId() {
    return preference == null ? null : preference.getId();
  }

  public UUID getProfileId() {
    return profile == null ? null : profile.getId();
  }

}
