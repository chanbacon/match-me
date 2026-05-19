package kood.matchme.backend.infrastructure.config;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import kood.matchme.backend.application.port.in.auth.LoginUseCase;
import kood.matchme.backend.application.port.in.auth.RegistrationUseCase;
import kood.matchme.backend.application.port.out.auth.JwtPort;
import kood.matchme.backend.domain.model.enums.ConnectionStatus;
import kood.matchme.backend.domain.model.enums.Gender;
import kood.matchme.backend.domain.model.enums.MusicGenre;
import kood.matchme.backend.domain.model.enums.Role;
import kood.matchme.backend.domain.model.enums.TravelPattern;
import kood.matchme.backend.domain.model.valueobject.Email;
import kood.matchme.backend.infrastructure.adapter.persistence.entity.BioEntity;
import kood.matchme.backend.infrastructure.adapter.persistence.entity.ConnectionEntity;
import kood.matchme.backend.infrastructure.adapter.persistence.entity.PreferenceEntity;
import kood.matchme.backend.infrastructure.adapter.persistence.entity.ProfileEntity;
import kood.matchme.backend.infrastructure.adapter.persistence.repository.AccountJpaRepository;
import kood.matchme.backend.infrastructure.adapter.persistence.repository.ConnectionJpaRepository;
import kood.matchme.backend.infrastructure.adapter.persistence.repository.UserJpaRepository;
import kood.matchme.backend.infrastructure.web.auth.AuthRequest;

/**
 * Creates test users with mock data.
 * 
 * <table>
 * <tr>
 * <th>email</th>
 * <th>password</th>
 * </tr>
 * <tr>
 * <td>foo@test.com</td>
 * <td>foo_password</td>
 * </tr>
 * <tr>
 * <td>bar@test.com</td>
 * <td>bar_password</td>
 * </tr>
 * <tr>
 * <td>baz@test.com</td>
 * <td>baz_password</td>
 * </tr>
 * </table>
 */
@Slf4j
@Configuration
@Profile({ "dev", "container" })
@RequiredArgsConstructor
@Order(Ordered.LOWEST_PRECEDENCE)
public class UserSeeder {

  private final LoginUseCase loginUseCase;
  private final RegistrationUseCase registerUseCase;
  private final JwtPort jwtService;
  private final AccountJpaRepository accountRepository;
  private final UserJpaRepository userRepository;
  private final ConnectionJpaRepository connectionRepository;

  @Bean
  CommandLineRunner initUsers() {
    return args -> {
      populateUsers();
    };
  }

  @Transactional
  private void populateUsers() {
    var users = List.of(
        new AuthRequest("foo@test.com", "foo_password"),
        new AuthRequest("bar@test.com", "bar_password"),
        new AuthRequest("baz@test.com", "baz_password"));

    if (accountRepository.count() == 0) {
      log.info("Creating test users...");
      users.stream()
          .map(this::createAccount)
          .forEach(log::info);
    }

    log.info("Test users:\n");
    users.stream()
        .map(this::loginAccount)
        .forEach(log::info);

    var fooUser = accountRepository.findByEmail(users.get(0).email())
        .get().getUser()
        .setName("Cat Sus");
    var barUser = accountRepository.findByEmail(users.get(1).email())
        .get().getUser()
        .setName("Cat Angy");
    var bazUser = accountRepository.findByEmail(users.get(2).email())
        .get().getUser()
        .setName("Cat Anon");

    fooUser.setProfilePictureUri("cat-sus.png");
    barUser.setProfilePictureUri("cat-angy.png");

    var fooBio = new BioEntity()
        .setId(UUID.randomUUID())
        .setGender(Gender.Male)
        .setLatitude(BigDecimal.valueOf(50))
        .setLongitude(BigDecimal.valueOf(30))
        .setMusicGenres(List.of(MusicGenre.Rock, MusicGenre.Classical, MusicGenre.Metal))
        .setRole(Role.Both)
        .setTalkativeLevel(5)
        .setTravelPatterns(List.of(TravelPattern.Daily))
        .setUser(fooUser);

    var barBio = new BioEntity()
        .setId(UUID.randomUUID())
        .setGender(Gender.Female)
        .setLatitude(BigDecimal.valueOf(50))
        .setLongitude(BigDecimal.valueOf(30.05))
        .setMusicGenres(List.of(MusicGenre.Jazz, MusicGenre.Classical, MusicGenre.Metal))
        .setRole(Role.Driver)
        .setTalkativeLevel(5)
        .setTravelPatterns(List.of(TravelPattern.Daily, TravelPattern.Flexible))
        .setUser(barUser);

    var bazBio = new BioEntity()
        .setId(UUID.randomUUID())
        .setGender(Gender.Male)
        .setLatitude(BigDecimal.valueOf(50.1))
        .setLongitude(BigDecimal.valueOf(30))
        .setMusicGenres(List.of(MusicGenre.Classical, MusicGenre.Metal))
        .setRole(Role.Both)
        .setTalkativeLevel(4)
        .setTravelPatterns(List.of(TravelPattern.Daily, TravelPattern.Flexible, TravelPattern.EventBased))
        .setUser(bazUser);

    var fooProfile = new ProfileEntity()
        .setId(UUID.randomUUID())
        .setAboutMe("A am foo!")
        .setUser(fooUser);

    var barProfile = new ProfileEntity()
        .setId(UUID.randomUUID())
        .setAboutMe("A am bar!")
        .setUser(barUser);

    var bazProfile = new ProfileEntity()
        .setId(UUID.randomUUID())
        .setAboutMe("A am baz!")
        .setUser(bazUser);

    var fooPreference = new PreferenceEntity()
        .setId(UUID.randomUUID())
        .setGenders(List.of(Gender.Female))
        .setRadius(100)
        .setRole(Role.Both)
        .setUser(fooUser);

    var barPreference = new PreferenceEntity()
        .setId(UUID.randomUUID())
        .setGenders(List.of(Gender.Male))
        .setRadius(100)
        .setRole(Role.Both)
        .setUser(barUser);

    var bazPreference = new PreferenceEntity()
        .setId(UUID.randomUUID())
        .setGenders(List.of(Gender.Male))
        .setRadius(140)
        .setRole(Role.Both)
        .setUser(bazUser);

    fooUser.setBio(fooBio);
    fooUser.setProfile(fooProfile);
    fooUser.setPreference(fooPreference);

    barUser.setBio(barBio);
    barUser.setProfile(barProfile);
    barUser.setPreference(barPreference);

    bazUser.setBio(bazBio);
    bazUser.setProfile(bazProfile);
    bazUser.setPreference(bazPreference);

    userRepository.save(fooUser);
    userRepository.save(barUser);
    userRepository.save(bazUser);

    var connectionFooBar = new ConnectionEntity()
        .setId(UUID.randomUUID())
        .setInitiator(fooUser)
        .setReceiver(barUser)
        .setInitiatedAt(Instant.now())
        .setAcceptedAt(Instant.now())
        .setStatus(ConnectionStatus.Accepted);

    connectionRepository.save(connectionFooBar);
  }

  private String createAccount(AuthRequest req) {
    var alreadyExists = accountRepository.findByEmail(req.email()).isPresent();
    if (!alreadyExists) {
      registerUseCase.register(
          new Email(req.email()),
          req.password());
    }

    return String.format("Created test user " + req.email());
  }

  private String loginAccount(AuthRequest req) {
    String token = loginUseCase.login(
        new Email(req.email()),
        req.password());

    var userId = jwtService.extractSubject(token);

    var info = Map.of(
        "email", req.email(),
        "password", req.password(),
        "id", userId,
        "token", token)
        .entrySet().parallelStream()
        .map(kv -> String.format("%12s ", kv.getKey()) + kv.getValue())
        .collect(Collectors.joining("\n"));
    return " -----------\n" + info;
  }

}
