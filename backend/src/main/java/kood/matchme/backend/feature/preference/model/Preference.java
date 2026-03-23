package kood.matchme.backend.feature.preference.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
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
  private String id;

  @NonNull
  @NotNull
  private Integer radius;

  @NonNull
  @NotNull
  private Integer talkativeLevel;

  @NonNull
  @NotNull
  @Enumerated(EnumType.STRING)
  private Role role;

  @NonNull
  @NotNull
  @ElementCollection(targetClass = Gender.class)
  @CollectionTable(name = "preference_genders", joinColumns = @JoinColumn(name = "preference_id", nullable = false))
  @Column(name = "gender", nullable = false)
  @Enumerated(EnumType.STRING)
  private List<Gender> genders = new ArrayList<>();

  @NonNull
  @NotNull
  @ElementCollection(targetClass = MusicGenre.class)
  @CollectionTable(name = "preference_music_genres", joinColumns = @JoinColumn(name = "preference_id", nullable = false))
  @Column(name = "music_genre", nullable = false)
  @Enumerated(EnumType.STRING)
  private List<MusicGenre> musicGenres = new ArrayList<>();

  @NonNull
  @NotNull
  @ElementCollection(targetClass = TravelPattern.class)
  @CollectionTable(name = "preference_travel_patterns", joinColumns = @JoinColumn(name = "preference_id", nullable = false))
  @Column(name = "travel_pattern", nullable = false)
  @Enumerated(EnumType.STRING)
  private List<TravelPattern> travelPatterns = new ArrayList<>();

  @NonNull
  @OneToOne(fetch = FetchType.LAZY, optional = false)
  private User user;
}
