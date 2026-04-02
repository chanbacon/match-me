package kood.matchme.backend.infrastructure.adapter.persistence.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;
import lombok.AccessLevel;

import kood.matchme.backend.domain.model.enums.*;
import kood.matchme.backend.domain.model.valueobject.Location;
import kood.matchme.backend.domain.model.valueobject.TalkativeLevel;

@Entity
@Table(name = "bios")
@Getter
@Setter
public class BioEntity implements JpaEntity {
  @Id
  private UUID id;

  @NotNull
  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  private Gender gender;

  @NotNull
  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  private Role role;

  @NotNull
  @ElementCollection(targetClass = MusicGenre.class)
  @CollectionTable(name = "bio_music_genres", joinColumns = @JoinColumn(name = "bio_id", nullable = false))
  @Column(name = "music_genre", nullable = false)
  @Enumerated(EnumType.STRING)
  private List<MusicGenre> musicGenres = new ArrayList<>();

  @NotNull
  @ElementCollection(targetClass = TravelPattern.class)
  @CollectionTable(name = "bio_travel_patterns", joinColumns = @JoinColumn(name = "bio_id", nullable = false))
  @Column(name = "travel_pattern", nullable = false)
  @Enumerated(EnumType.STRING)
  private List<TravelPattern> travelPatterns = new ArrayList<>();

  @NotNull
  @Min(TalkativeLevel.MIN_TALKATIVE_LEVEL)
  @Max(TalkativeLevel.MAX_TALKATIVE_LEVEL)
  @Column(nullable = false)
  private Integer talkativeLevel;

  @NotNull
  @Min(Location.LATITUDE_MIN)
  @Max(Location.LATITUDE_MAX)
  @Column(nullable = false, precision = 9, scale = 6)
  private BigDecimal latitude;

  @NotNull
  @Min(Location.LONGITUDE_MIN)
  @Max(Location.LONGITUDE_MAX)
  @Column(nullable = false, precision = 9, scale = 6)
  private BigDecimal longitude;

  @NotNull
  @OneToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(nullable = false)
  private UserEntity user;

  @Setter(AccessLevel.PROTECTED)
  @ManyToMany(cascade = { CascadeType.PERSIST, CascadeType.MERGE })
  @JoinTable(name = "bio_city", joinColumns = @JoinColumn(name = "bio_id"), inverseJoinColumns = @JoinColumn(name = "city_id"))
  private List<CityEntity> frequentDestinations = new ArrayList<>();

  public UUID getUserId() {
    return user.getId();
  }

}
