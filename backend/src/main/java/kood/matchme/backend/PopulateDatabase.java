package kood.matchme.backend;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import kood.matchme.backend.feature.auth.dto.v1.AuthRequest;
import kood.matchme.backend.feature.auth.services.AuthService;
import kood.matchme.backend.feature.auth.services.JwtService;
import kood.matchme.backend.feature.city.dto.v1.CityCreate;
import kood.matchme.backend.feature.city.model.City;
import kood.matchme.backend.feature.city.repository.CityRepository;
import kood.matchme.backend.feature.user.repository.UserRepository;

@Slf4j
@Configuration
@RequiredArgsConstructor
@Order(Ordered.LOWEST_PRECEDENCE)
public class PopulateDatabase {

  private final AuthService authService;
  private final JwtService jwtService;
  private final UserRepository userRepository;
  private final CityRepository cityRepository;

  @Bean
  CommandLineRunner initDatabase() {
    return args -> {
      populateUsers();
      populateCities();
    };
  }

  private void populateUsers() {
    var users = List.of(
        new AuthRequest("foo@test.com", "foo_password"),
        new AuthRequest("bar@test.com", "bar_password"),
        new AuthRequest("baz@test.com", "baz_password"));

    if (userRepository.count() == 0) {
      users.forEach(req -> {
        if (userRepository.findByEmail(req.getEmail()).isEmpty())
          authService.register(req.getEmail(), req.getPassword());
        log.info("Created test user '{}'", req.getEmail());
      });
    }

    var msg = users.stream().map(req -> {
      var token = authService.login(req.getEmail(), req.getPassword()).getAccessToken();
      var userId = jwtService.extractSubject(token);

      var info = Map.of(
          "email", req.getEmail(),
          "password", req.getPassword(),
          "id", userId,
          "token", token)
          .entrySet().stream()
          .map(kv -> String.format("%12s ", kv.getKey()) + kv.getValue())
          .collect(Collectors.joining("\n"));
      return " -----------\n" + info;
    }).collect(Collectors.joining("\n"));

    log.info("Test users:\n" + msg);
  }

  private void populateCities() {
    var cities = List.of(
        new CityCreate("Tallinn", 59.4370, 24.7536),
        new CityCreate("Tartu", 58.3780, 26.7285),
        new CityCreate("Narva", 59.3797, 28.1911),
        new CityCreate("Pärnu", 58.3859, 24.4971),
        new CityCreate("Kohtla-Järve", 59.3992, 27.2731),
        new CityCreate("Viljandi", 58.3639, 25.5900),
        new CityCreate("Rakvere", 59.3461, 26.3558),
        new CityCreate("Maardu", 59.4758, 25.0242),
        new CityCreate("Kuressaare", 58.2550, 22.4919),
        new CityCreate("Sillamäe", 59.3950, 27.7658),
        new CityCreate("Valga", 57.7772, 26.0311),
        new CityCreate("Võru", 57.8414, 26.9958),
        new CityCreate("Jõhvi", 59.3583, 27.4117),
        new CityCreate("Haapsalu", 58.9431, 23.5414),
        new CityCreate("Keila", 59.3031, 24.4239),
        new CityCreate("Paide", 58.8858, 25.5572),
        new CityCreate("Türi", 58.8106, 25.4300),
        new CityCreate("Tapa", 59.2600, 25.9583),
        new CityCreate("Põlva", 58.0583, 27.0500),
        new CityCreate("Kiviõli", 59.3517, 26.9631),
        new CityCreate("Elva", 58.2250, 26.4139),
        new CityCreate("Saue", 59.3214, 24.5519),
        new CityCreate("Jõgeva", 58.7458, 26.3917),
        new CityCreate("Rapla", 59.0019, 24.7933),
        new CityCreate("Põltsamaa", 58.6531, 25.9717));

    cities.stream()
        .filter(c -> cityRepository.findByName(c.getName()).isEmpty())
        .map(c -> new City(c.getName(), c.getLatitude(), c.getLongitude()))
        .forEach(cityRepository::save);
  }
}
