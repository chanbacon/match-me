package kood.matchme.backend.feature.city.controllers.v1;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kood.matchme.backend.feature.city.dto.v1.CityGet;

@RestController
@RequestMapping("/api/v1/users/{userId}/cities")
@PreAuthorize("#userId == authentication.principal")
public class CityByUserIdController {

  @GetMapping
  public ResponseEntity<List<CityGet>> getCitiesByUserId(
      @PathVariable String userId) {
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }

}
