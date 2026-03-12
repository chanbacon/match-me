package kood.matchme.backend.feature.bio.model;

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
  String id;

  @NonNull
  @NotNull
  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  Gender gender;

  @NonNull
  @NotNull
  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  Role role;

  @NonNull
  @NotNull
  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  MusicGenre musicGenre;

  @NonNull
  @NotNull
  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  TravelPattern travelPattern;

  @NonNull
  @NotNull
  @Min(0)
  @Max(7)
  @Column(nullable = false)
  Integer talkativeLevel;

  @NonNull
  @NotNull
  @Column(nullable = false)
  @Pattern(regexp = City.GEO_COORD_REGEXP)
  String latitude;

  @NonNull
  @NotNull
  @Column(nullable = false)
  @Pattern(regexp = City.GEO_COORD_REGEXP)
  String longitude;

  @NonNull
  @NotNull
  @OneToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false)
  User user;

  @Setter(AccessLevel.PROTECTED)
  @ManyToMany(cascade = { CascadeType.PERSIST, CascadeType.MERGE })
  @JoinTable(name = "bio_city", joinColumns = @JoinColumn(name = "bio_id"), inverseJoinColumns = @JoinColumn(name = "city_id"))
  List<City> cities = new ArrayList<>();
}
