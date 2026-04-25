package kood.matchme.backend.application.service;

import java.util.List;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.in.connection.FriendsQueryUseCase;
import kood.matchme.backend.application.port.in.recommendation.RecommendationQueryUseCase;
import kood.matchme.backend.application.port.in.userdata.BioUseCase;
import kood.matchme.backend.application.port.out.UserDataRepositoryPort;
import kood.matchme.backend.application.port.out.city.CitySearchPort;
import kood.matchme.backend.domain.exception.AlreadyExists;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.Bio;
import kood.matchme.backend.domain.model.City;
import kood.matchme.backend.domain.model.Connection;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.enums.ConnectionStatus;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.view.BioView;

@DomainService
@RequiredArgsConstructor
public class BioService implements BioUseCase {

  private final UserDataRepositoryPort<Bio> bioRepository;
  private final CitySearchPort citySearchPort;
  private final FriendsQueryUseCase friendsQueryService;
  private final RecommendationQueryUseCase recommendationService;

  @Override
  public BioView get(Id<User> callerId, Id<User> otherId) {
    if (callerId.equals(otherId)) {
      var bio = bioRepository.findByUserId(otherId)
          .orElseThrow(() -> new NotFound("Profile"));
      var frequentDestinations = mapCityIdsToNames(bio.frequentDestinationIds());
      return BioView.of(bio, frequentDestinations);
    }

    var connectionStatus = friendsQueryService.between(otherId, callerId)
        .map(Connection::status);

    var areFriends = connectionStatus
        .filter(ConnectionStatus.Accepted::equals)
        .isPresent();
    var isFriendshipPending = connectionStatus
        .filter(ConnectionStatus.Pending::equals)
        .isPresent();
    var isRecommended = recommendationService.get(callerId).parallelStream()
        .anyMatch(m -> m.userId().equals(otherId));

    if (!(isRecommended || isFriendshipPending || areFriends))
      throw new NotFound("User");

    var bio = bioRepository.findByUserId(otherId)
        .orElseThrow(() -> new NotFound("Bio"));

    var frequentDestinations = mapCityIdsToNames(bio.frequentDestinationIds());
    var view = BioView.of(bio, frequentDestinations);
    return view;
  }

  @Override
  public BioView create(Id<User> callerId, Bio.New newBio) {
    var existing = bioRepository.findByUserId(callerId);

    if (existing.isPresent())
      throw new AlreadyExists("Bio");

    var frequentDestinationIds = mapCityNamesToIds(newBio.frequentDestinations());

    var bio = new Bio(
        Id.random(),
        newBio.gender(),
        newBio.role(),
        newBio.musicGenres(),
        newBio.travelPatterns(),
        newBio.talkativeLevel(),
        newBio.location(),
        frequentDestinationIds,
        callerId);

    bioRepository.save(bio);

    var frequentDestinations = mapCityIdsToNames(bio.frequentDestinationIds());
    var view = BioView.of(bio, frequentDestinations);
    return view;
  }

  @Override
  public BioView replace(Id<User> callerId, Bio.New newBio) {
    var existing = bioRepository.findByUserId(callerId);

    var bioId = existing.map(Bio::id)
        .orElse(Id.random());

    var frequentDestinationIds = mapCityNamesToIds(newBio.frequentDestinations());

    var bio = new Bio(
        bioId,
        newBio.gender(),
        newBio.role(),
        newBio.musicGenres(),
        newBio.travelPatterns(),
        newBio.talkativeLevel(),
        newBio.location(),
        frequentDestinationIds,
        callerId);

    bioRepository.save(bio);

    var frequentDestinations = mapCityIdsToNames(bio.frequentDestinationIds());
    var view = BioView.of(bio, frequentDestinations);
    return view;
  }

  @Override
  public BioView update(Id<User> callerId, Bio.Partial updates) {
    var original = bioRepository.findByUserId(callerId)
        .orElseThrow(() -> new NotFound("Bio"));

    var frequentDestinationIds = updates.frequentDestinations()
        .map(this::mapCityNamesToIds);

    var bio = new Bio(
        original.id(),
        updates.gender().orElse(original.gender()),
        updates.role().orElse(original.role()),
        updates.musicGenres().orElse(original.musicGenres()),
        updates.travelPatterns().orElse(original.travelPatterns()),
        updates.talkativeLevel().orElse(original.talkativeLevel()),
        updates.location().orElse(original.location()),
        frequentDestinationIds.orElse(original.frequentDestinationIds()),
        original.userId());

    bioRepository.save(bio);

    var frequentDestinations = mapCityIdsToNames(bio.frequentDestinationIds());
    var view = BioView.of(bio, frequentDestinations);
    return view;
  }

  private List<String> mapCityIdsToNames(List<Id<City>> cityIds) {
    return cityIds.stream()
        .map(id -> citySearchPort.findById(id)
            .map(City::name)
            .orElseThrow(() -> new IllegalStateException("Invalid city id")))
        .toList();
  }

  private List<Id<City>> mapCityNamesToIds(List<String> cityNames) {
    return cityNames.stream()
        .map(name -> citySearchPort.findByNameExact(name)
            .map(City::id)
            .orElseThrow(() -> new NotFound("City '" + name + "'")))
        .toList();
  }

}
