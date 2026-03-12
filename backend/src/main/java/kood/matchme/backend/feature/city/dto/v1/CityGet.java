package kood.matchme.backend.feature.city.dto.v1;

import lombok.*;

@Setter
@RequiredArgsConstructor
public class CityGet {
  @NonNull
  String id;

  @NonNull
  String name;

  @NonNull
  String latitude;

  @NonNull
  String longtitude;
}
