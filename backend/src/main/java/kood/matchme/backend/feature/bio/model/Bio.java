package kood.matchme.backend.feature.bio.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import kood.matchme.backend.feature.city.model.City;
import kood.matchme.backend.feature.user.model.User;

@Entity
@Getter
@Setter
@RequiredArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Bio {
  @Setter(AccessLevel.PROTECTED)
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String id;

  @NonNull
  @NotNull
  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  private Gender gender;

  @NonNull
  @NotNull
  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  private Role role;

  @NonNull
  @NotNull
  @ElementCollection(targetClass = MusicGenre.class)
  @CollectionTable(name = "bio_music_genres", joinColumns = @JoinColumn(name = "bio_id", nullable = false))
  @Column(name = "music_genre", nullable = false)
  @Enumerated(EnumType.STRING)
  private List<MusicGenre> musicGenres = new ArrayList<>();

  @NonNull
  @NotNull
  @ElementCollection(targetClass = TravelPattern.class)
  @CollectionTable(name = "bio_travel_patterns", joinColumns = @JoinColumn(name = "bio_id", nullable = false))
  @Column(name = "travel_pattern", nullable = false)
  @Enumerated(EnumType.STRING)
  private List<TravelPattern> travelPatterns = new ArrayList<>();

  public static final int MIN_TALKATIVE_LEVEL = 0;
  public static final int MAX_TALKATIVE_LEVEL = 7;
  @NonNull
  @NotNull
  @Min(MIN_TALKATIVE_LEVEL)
  @Max(MAX_TALKATIVE_LEVEL)
  @Column(nullable = false)
  private Integer talkativeLevel;

  @NonNull
  @NotNull
  @Min(City.LATITUDE_MIN)
  @Max(City.LATITUDE_MAX)
  @Column(nullable = false, precision = 9, scale = 6)
  private BigDecimal latitude;

  @NonNull
  @NotNull
  @Min(City.LONGITUDE_MIN)
  @Max(City.LONGITUDE_MAX)
  @Column(nullable = false, precision = 9, scale = 6)
  private BigDecimal longitude;

  @NonNull
  @NotNull
  @OneToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false)
  private User user;

  @Setter(AccessLevel.PROTECTED)
  @ManyToMany(cascade = { CascadeType.PERSIST, CascadeType.MERGE })
  @JoinTable(name = "bio_city", joinColumns = @JoinColumn(name = "bio_id"), inverseJoinColumns = @JoinColumn(name = "city_id"))
  private List<City> cities = new ArrayList<>();
}
