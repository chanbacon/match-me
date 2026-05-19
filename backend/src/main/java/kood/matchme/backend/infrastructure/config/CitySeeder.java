package kood.matchme.backend.infrastructure.config;

import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.Location;
import kood.matchme.backend.infrastructure.adapter.persistence.entity.CityEntity;
import kood.matchme.backend.infrastructure.adapter.persistence.repository.CityJpaRepository;

/**
 * Inserts common estonian cities into the database.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
@Order(Ordered.LOWEST_PRECEDENCE)
public class CitySeeder {

  private final CityJpaRepository cityRepository;

  @Bean
  CommandLineRunner initDatabase() {
    return args -> {
      populateCities();
    };
  }

  private record CityInfo(String name, Location location) {
  }

  @Transactional
  private void populateCities() {
    var cities = List.of(
        new CityInfo("Tallinn", new Location(59.4370, 24.7536)),
        new CityInfo("Tartu", new Location(58.3780, 26.7285)),
        new CityInfo("Narva", new Location(59.3797, 28.1911)),
        new CityInfo("Pärnu", new Location(58.3859, 24.4971)),
        new CityInfo("Kohtla-Järve", new Location(59.3992, 27.2731)),
        new CityInfo("Viljandi", new Location(58.3639, 25.5900)),
        new CityInfo("Rakvere", new Location(59.3461, 26.3558)),
        new CityInfo("Maardu", new Location(59.4758, 25.0242)),
        new CityInfo("Kuressaare", new Location(58.2550, 22.4919)),
        new CityInfo("Sillamäe", new Location(59.3950, 27.7658)),
        new CityInfo("Valga", new Location(57.7772, 26.0311)),
        new CityInfo("Võru", new Location(57.8414, 26.9958)),
        new CityInfo("Jõhvi", new Location(59.3583, 27.4117)),
        new CityInfo("Haapsalu", new Location(58.9431, 23.5414)),
        new CityInfo("Keila", new Location(59.3031, 24.4239)),
        new CityInfo("Paide", new Location(58.8858, 25.5572)),
        new CityInfo("Türi", new Location(58.8106, 25.4300)),
        new CityInfo("Tapa", new Location(59.2600, 25.9583)),
        new CityInfo("Põlva", new Location(58.0583, 27.0500)),
        new CityInfo("Kiviõli", new Location(59.3517, 26.9631)),
        new CityInfo("Elva", new Location(58.2250, 26.4139)),
        new CityInfo("Saue", new Location(59.3214, 24.5519)),
        new CityInfo("Jõgeva", new Location(58.7458, 26.3917)),
        new CityInfo("Rapla", new Location(59.0019, 24.7933)),
        new CityInfo("Põltsamaa", new Location(58.6531, 25.9717)));

    cities.stream()
        .filter(c -> cityRepository.findByName(c.name()).isEmpty())
        .map(c -> {
          var city = new CityEntity()
              .setId(Id.random().id())
              .setName(c.name())
              .setLatitude(c.location().latitude())
              .setLongitude(c.location().longitude());
          return city;
        })
        .forEach(cityRepository::save);
  }
}
