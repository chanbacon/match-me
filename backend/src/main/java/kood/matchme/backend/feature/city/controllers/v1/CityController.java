package kood.matchme.backend.feature.city.controllers.v1;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import kood.matchme.backend.feature.city.dto.v1.CityCreate;
import kood.matchme.backend.feature.city.dto.v1.CityGet;

@RestController
@RequestMapping("/api/v1/cities")
public class CityController {

  @PostMapping
  public ResponseEntity<CityGet> post(
      @Valid @RequestBody CityCreate city) {
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }

  @GetMapping
  public ResponseEntity<CityGet> get() {
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }

  @GetMapping("/{id}")
  public ResponseEntity<CityGet> getById(@PathVariable String id) {
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }

  @GetMapping("/search&name={name}")
  public ResponseEntity<CityGet> seatchByName(@PathVariable String name) {
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }

}
