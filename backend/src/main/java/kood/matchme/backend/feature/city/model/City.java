package kood.matchme.backend.feature.city.model;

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
  public static final String GEO_COORD_REGEXP = "^-?\\d+(\\.\\d+)?";

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  String id;

  @NonNull
  @NotBlank
  @Column(nullable = false)
  String name;

  @NonNull
  @NotBlank
  @Pattern(regexp = City.GEO_COORD_REGEXP)
  @Column(nullable = false)
  String latitude;

  @NonNull
  @NotBlank
  @Pattern(regexp = City.GEO_COORD_REGEXP)
  @Column(nullable = false)
  String longitude;

  @ManyToMany(mappedBy = "cities")
  List<Bio> bios = new ArrayList<>();
}
