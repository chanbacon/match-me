package kood.matchme.backend.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kood.matchme.backend.TestFixtures;
import kood.matchme.backend.application.port.out.UserDataRepositoryPort;
import kood.matchme.backend.application.port.out.UserRepositoryPort;
import kood.matchme.backend.application.port.out.auth.AuthenticationPort;
import kood.matchme.backend.application.service.RecommendationService;
import kood.matchme.backend.domain.model.AuthContext;
import kood.matchme.backend.domain.model.Bio;
import kood.matchme.backend.domain.model.City;
import kood.matchme.backend.domain.model.Preference;
import kood.matchme.backend.domain.model.enums.Gender;
import kood.matchme.backend.domain.model.enums.MusicGenre;
import kood.matchme.backend.domain.model.enums.Role;
import kood.matchme.backend.domain.model.enums.TravelPattern;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.Location;
import kood.matchme.backend.domain.model.valueobject.SearchRadius;
import kood.matchme.backend.domain.model.valueobject.TalkativeLevel;

@ExtendWith(MockitoExtension.class)
public class RecommendationServiceTest {

  @Mock
  AuthenticationPort authPort;
  @Mock
  UserRepositoryPort userRepo;
  @Mock(name = "bioRepository")
  UserDataRepositoryPort<Bio> bioRepository;
  @Mock(name = "preferenceRepository")
  UserDataRepositoryPort<Preference> preferenceRepository;

  RecommendationService service;

  @BeforeEach
  void setUp() {
    service = new RecommendationService(authPort, userRepo, preferenceRepository, bioRepository);
  }

  @Test
  void get_returnsRecommendedUsers() {
    var cities = Arrays.stream(new int[20])
        .mapToObj(x -> Id.<City>random())
        .toList();

    var user = TestFixtures.user("User");

    var userBio = new Bio(
        Id.random(), Gender.Male, Role.Driver,
        List.of(MusicGenre.Classical, MusicGenre.Rock, MusicGenre.Metal),
        List.of(TravelPattern.Daily, TravelPattern.EventBased),
        new TalkativeLevel(3),
        new Location(20, 30),
        List.of(
            cities.get(0),
            cities.get(1),
            cities.get(4),
            cities.get(5),
            cities.get(11)),
        user.id());

    var userPreference = new Preference(
        Id.random(),
        new SearchRadius(20),
        new TalkativeLevel(3),
        Role.Passenger,
        List.of(Gender.Female),
        user.id());

    var perfect = TestFixtures.user("Perfect");
    var perfectBio = new Bio(
        Id.random(), Gender.Female, Role.Passenger,
        List.of(MusicGenre.Classical, MusicGenre.Rock),
        List.of(TravelPattern.Daily, TravelPattern.Flexible),
        new TalkativeLevel(4),
        new Location(20, 30),
        List.of(
            cities.get(1),
            cities.get(4),
            cities.get(11)),
        perfect.id());

    var almostPerfect = TestFixtures.user("Perfect");
    var almostPerfectBio = new Bio(
        Id.random(), Gender.Female, Role.Passenger,
        List.of(MusicGenre.Classical, MusicGenre.Jazz),
        List.of(TravelPattern.Daily, TravelPattern.Flexible),
        new TalkativeLevel(4),
        new Location(20.02, 30),
        List.of(
            cities.get(1),
            cities.get(4),
            cities.get(11)),
        almostPerfect.id());

    var average = TestFixtures.user("Average");
    var averageBio = new Bio(
        Id.random(), Gender.Female, Role.Both,
        List.of(MusicGenre.Classical, MusicGenre.Rock, MusicGenre.Metal),
        List.of(TravelPattern.EventBased),
        new TalkativeLevel(7),
        new Location(20.02, 29.99),
        List.of(
            cities.get(2),
            cities.get(4),
            cities.get(5),
            cities.get(16)),
        average.id());

    var awful = TestFixtures.user("Awful");
    var awfulBio = new Bio(
        Id.random(), Gender.Male, Role.Driver,
        List.of(MusicGenre.Pop, MusicGenre.Rap, MusicGenre.Jazz),
        List.of(TravelPattern.Weekend),
        new TalkativeLevel(7),
        new Location(21, 31),
        List.of(
            cities.get(13),
            cities.get(14),
            cities.get(17)),
        awful.id());

    when(authPort.getContext())
        .thenReturn(new AuthContext(user.id()));

    when(userRepo.findAllIds())
        .thenReturn(List.of(user.id(), perfect.id(), almostPerfect.id(), average.id(), awful.id()));
    when(preferenceRepository.findByUserId(user.id()))
        .thenReturn(Optional.of(userPreference));
    when(bioRepository.findByUserId(user.id()))
        .thenReturn(Optional.of(userBio));

    when(bioRepository.findByUserId(perfect.id()))
        .thenReturn(Optional.of(perfectBio));
    when(bioRepository.findByUserId(almostPerfect.id()))
        .thenReturn(Optional.of(almostPerfectBio));
    when(bioRepository.findByUserId(average.id()))
        .thenReturn(Optional.of(averageBio));
    when(bioRepository.findByUserId(awful.id()))
        .thenReturn(Optional.of(awfulBio));

    var recommendations = service.get();

    assertEquals(false, recommendations.parallelStream().anyMatch(m -> m.userId().equals(user.id())));
    assertEquals(false, recommendations.parallelStream().anyMatch(m -> m.userId().equals(awful.id())));
    assertEquals(perfect.id(), recommendations.get(0).userId());
    assertEquals(almostPerfect.id(), recommendations.get(1).userId());
    assertEquals(average.id(), recommendations.get(2).userId());
  }
}
