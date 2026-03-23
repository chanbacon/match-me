package kood.matchme.backend.feature.city.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import kood.matchme.backend.feature.bio.model.Bio;

@Entity
@Getter
@Setter
@RequiredArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class City {
  public static final long LATITUDE_MIN = -90;
  public static final long LATITUDE_MAX = 90;
  public static final long LONGITUDE_MIN = -180;
  public static final long LONGITUDE_MAX = 180;

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String id;

  @NonNull
  @NotBlank
  @Column(nullable = false)
  private String name;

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

  @ManyToMany(mappedBy = "cities")
  private List<Bio> bios = new ArrayList<>();
}
