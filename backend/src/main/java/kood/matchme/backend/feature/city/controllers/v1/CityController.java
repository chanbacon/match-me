package kood.matchme.backend.feature.city.controllers.v1;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import kood.matchme.backend.feature.city.dto.v1.CityCreate;
import kood.matchme.backend.feature.city.dto.v1.CityGet;
import kood.matchme.backend.feature.city.services.CityService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/cities")
@RequiredArgsConstructor
public class CityController {

  private final CityService cityService;

  @PostMapping
  public ResponseEntity<CityGet> post(
      @Valid @RequestBody CityCreate cityCreate) {
    var city = cityService.create(cityCreate);
    return ResponseEntity
        .created(URI.create("/api/v1/cities/" + city.getId()))
        .body(city);
  }

  @GetMapping("/search")
  public ResponseEntity<List<CityGet>> searchByName(@RequestParam String name) {
    var cities = cityService.searchByName(name).stream().limit(10).toList();
    return ResponseEntity.ok(cities);
  }
  
  @GetMapping("/{id}")
  public ResponseEntity<CityGet> getById(@PathVariable String id) {
    var city = cityService.getById(id);
    return ResponseEntity.ok(city);
  }

  @GetMapping
  public ResponseEntity<List<CityGet>> get() {
    var cities = cityService.getAll();
    return ResponseEntity.ok(cities);
  }

}
