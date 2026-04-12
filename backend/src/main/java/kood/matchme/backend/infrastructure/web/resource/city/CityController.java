package kood.matchme.backend.infrastructure.web.resource.city;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.*;
import kood.matchme.backend.application.port.in.city.CityQueryUseCase;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.Location;
import kood.matchme.backend.domain.model.valueobject.SearchRadius;
import kood.matchme.backend.infrastructure.mapper.domain.CityMapper;

@RestController
@RequestMapping("/api/cities")
@RequiredArgsConstructor
public class CityController {

  private final CityQueryUseCase queryCityService;
  private final CityMapper mapper;

  @GetMapping("/byName")
  public ResponseEntity<List<CityResponse>> findByName(
      @RequestParam String name) {
    var cities = queryCityService.byName(name).parallelStream()
        .limit(10)
        .map(mapper::toDto)
        .toList();
    return ResponseEntity.ok(cities);
  }

  @GetMapping("/inRange")
  public ResponseEntity<List<CityResponse>> findInRange(
      @RequestParam @Min(Location.LATITUDE_MIN) @Max(Location.LATITUDE_MAX) double latitude,
      @RequestParam @Min(Location.LONGITUDE_MIN) @Max(Location.LONGITUDE_MAX) double longitude,
      @RequestParam @Positive double radius) {
    var location = new Location(latitude, longitude);
    var searchRadius = new SearchRadius(radius);
    var cities = queryCityService.inRange(location, searchRadius).parallelStream()
        .limit(10)
        .map(mapper::toDto)
        .toList();
    return ResponseEntity.ok(cities);
  }

  @GetMapping("/{id}")
  public ResponseEntity<CityResponse> getById(@PathVariable String id) {
    var city = queryCityService.byId(Id.of(id));
    var dto = mapper.toDto(city);
    return ResponseEntity.ok(dto);
  }

  @GetMapping
  public ResponseEntity<List<CityResponse>> get() {
    var cities = queryCityService.all().parallelStream()
        .map(mapper::toDto)
        .toList();
    return ResponseEntity.ok(cities);
  }

}
