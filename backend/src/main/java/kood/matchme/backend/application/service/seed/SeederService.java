package kood.matchme.backend.application.service.seed;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import lombok.RequiredArgsConstructor;
import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;

import kood.matchme.backend.application.port.in.user.SeedUsersUseCase;
import kood.matchme.backend.application.port.out.ImageRepositoryPort;
import kood.matchme.backend.application.port.out.UserDataRepositoryPort;
import kood.matchme.backend.application.port.out.UserRepositoryPort;
import kood.matchme.backend.application.port.out.auth.PasswordPort;
import kood.matchme.backend.application.port.out.auth.RegisterPort;
import kood.matchme.backend.application.port.out.city.CitySearchPort;
import kood.matchme.backend.application.service.DomainService;
import kood.matchme.backend.domain.model.*;
import kood.matchme.backend.domain.model.enums.*;
import kood.matchme.backend.domain.model.valueobject.*;

@Slf4j
@DomainService
@RequiredArgsConstructor
@ExtensionMethod(RandomExtensions.class)
public class SeederService implements SeedUsersUseCase {

  static ThreadLocalRandom random() {
    return ThreadLocalRandom.current();
  }

  private final UserRepositoryPort userRepository;
  private final UserDataRepositoryPort<Profile> profileRepository;
  private final UserDataRepositoryPort<Bio> bioRepository;
  private final UserDataRepositoryPort<Preference> preferenceRepository;

  private final CitySearchPort citySearchPort;
  private final ImageRepositoryPort imageRepository;

  private final RegisterPort registerPort;
  private final PasswordPort passwordPort;

  private static final double MAX_SEARCH_RADIUS_KM = 100;
  private static final double MAX_LOCATION_OFFSET_KM = 1;
  private static final int MAX_ACCOUNT_AGE_DAYS = 30;

  record SeedTuple(Account account, User user, Bio bio, Profile profile, Preference preference) {
  }

  @Override
  public List<SeederResult> seed(int amount) {
    var cities = citySearchPort.findAll();
    var images = imageRepository.findAll();

    var password = "test_password";
    var encoded_password = passwordPort.encode(password);

    var start = System.currentTimeMillis();

    var result = IntStream.range(0, amount)
        .parallel()
        .mapToObj(i -> {
          Id<User> userId = Id.random();
          Id<Account> accountId = Id.random();
          Id<Profile> profileId = Id.random();
          Id<Bio> bioId = Id.random();
          Id<Preference> preferenceId = Id.random();

          var gender = Gender.values().random();
          var name = getRandomName(gender);
          var email = getRandomEmail(name);

          var user = new User(
              userId,
              name,
              images.random(),
              accountId,
              Optional.of(bioId),
              Optional.of(profileId),
              Optional.of(preferenceId),
              List.of());

          var account = new Account(
              accountId,
              email,
              encoded_password,
              getRandomInstantInPast(),
              Optional.empty(),
              userId);

          var bio = new Bio(
              bioId, gender,
              Role.values().random(),
              MusicGenre.values().randoms(),
              TravelPattern.values().randoms(),
              getRandomTalkativeLevel(),
              getRandomLocation(cities),
              cities.randoms().parallelStream().map(City::id).toList(),
              userId);

          var profile = new Profile(
              profileId,
              "This is me. I like cats",
              userId);

          var preference = new Preference(
              preferenceId,
              getRandomSearchRadius(),
              Role.values().random(),
              Gender.values().randoms(),
              userId);

          return new SeedTuple(account, user, bio, profile, preference);
        }).toList();

    var end = System.currentTimeMillis();

    log.warn(String.format("Adding %s accounts took %s milliseconds", amount, end - start));

    registerPort.saveAll(
        result.parallelStream().map(SeedTuple::account).toList(),
        result.parallelStream().map(SeedTuple::user).toList());
    bioRepository.saveAll(
        result.parallelStream().map(SeedTuple::bio).toList());
    profileRepository.saveAll(
        result.parallelStream().map(SeedTuple::profile).toList());
    preferenceRepository.saveAll(
        result.parallelStream().map(SeedTuple::preference).toList());

    return result.parallelStream()
        .map(s -> new SeederResult(
            s.user().name(),
            s.account().email(),
            password))
        .toList();
  }

  @Override
  public void purge() {
    userRepository.deleteAll();
  }

  private String getRandomName(Gender gender) {
    List<String> nameList = switch (gender) {
      case Gender.Female -> SeedData.FEMALE_NAMES;
      case Gender.Male -> SeedData.MALE_NAMES;
      default -> Stream.concat(SeedData.FEMALE_NAMES.stream(), SeedData.MALE_NAMES.stream()).toList();
    };

    var name = nameList.random();
    var surname = SeedData.SURNAMES.random();
    return name + " " + surname;
  }

  private Email getRandomEmail(String name) {
    var email = name.toLowerCase()
        .replace(" ", ".")
        .replace("-", "_")
        .replaceAll("[^a-zA-Z._]", "x")
        + "."
        + UUID.randomUUID().toString().split("-")[0]
        + "@"
        + SeedData.EMAIL_PROVIDERS.random();
    return new Email(email);
  }

  private Instant getRandomInstantInPast() {
    var days = Duration.ofDays(random().nextInt(MAX_ACCOUNT_AGE_DAYS));
    return Instant.now().minus(days);
  }

  private TalkativeLevel getRandomTalkativeLevel() {
    var level = random().nextInt(TalkativeLevel.MIN_TALKATIVE_LEVEL, TalkativeLevel.MAX_TALKATIVE_LEVEL);
    return new TalkativeLevel(level);
  }

  private SearchRadius getRandomSearchRadius() {
    return new SearchRadius(random().nextDouble(MAX_SEARCH_RADIUS_KM));
  }

  private Location getRandomLocation(List<City> cities) {
    var location = cities.random().location();

    var direction = random().nextDouble(2 * Math.PI);
    var distanceKm = random().nextDouble(MAX_LOCATION_OFFSET_KM);

    return location.move(direction, distanceKm);
  }

}
