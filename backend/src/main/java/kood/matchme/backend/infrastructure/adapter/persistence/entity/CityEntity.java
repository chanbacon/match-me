package kood.matchme.backend.infrastructure.adapter.persistence.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

import kood.matchme.backend.domain.model.valueobject.Location;

@Entity
@Table(name = "cities")
@Getter
@Setter
public class CityEntity implements JpaEntity {
  @Id
  private UUID id;

  @NotBlank
  @Column(nullable = false)
  private String name;

  @NotNull
  @Min(Location.LATITUDE_MIN)
  @Max(Location.LATITUDE_MAX)
  @Column(nullable = false)
  private double latitude;

  @NotNull
  @Min(Location.LONGITUDE_MIN)
  @Max(Location.LONGITUDE_MAX)
  @Column(nullable = false)
  private double longitude;

  @ManyToMany(mappedBy = "frequentDestinations")
  private List<BioEntity> bios = new ArrayList<>();
}
