package kood.matchme.backend.application.service;

import lombok.RequiredArgsConstructor;

import java.util.List;

import kood.matchme.backend.application.port.in.userdata.BioUseCase;
import kood.matchme.backend.application.port.out.UserDataRepositoryPort;
import kood.matchme.backend.application.port.out.auth.AuthenticationPort;
import kood.matchme.backend.application.port.out.city.CitySearchPort;
import kood.matchme.backend.domain.exception.AlreadyExists;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.Bio;
import kood.matchme.backend.domain.model.City;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.view.BioView;

@DomainService
@RequiredArgsConstructor
public class BioService implements BioUseCase {

  private final UserDataRepositoryPort<Bio> bioRepository;
  private final AuthenticationPort auth;
  private final CitySearchPort citySearchPort;

  @Override
  public BioView get() {
    var userId = auth.getContext().id();
    var bio = bioRepository.findByUserId(userId)
        .orElseThrow(() -> new NotFound("Bio"));

    var frequentDestinations = mapCityIdsToNames(bio.frequentDestinationIds());
    var view = BioView.of(bio, frequentDestinations);
    return view;
  }

  @Override
  public BioView create(Bio.New newBio) {
    var userId = auth.getContext().id();
    var existing = bioRepository.findByUserId(userId);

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
        userId);

    bioRepository.save(bio);

    var frequentDestinations = mapCityIdsToNames(bio.frequentDestinationIds());
    var view = BioView.of(bio, frequentDestinations);
    return view;
  }

  @Override
  public BioView replace(Bio.New newBio) {
    var userId = auth.getContext().id();
    var existing = bioRepository.findByUserId(userId);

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
        userId);

    bioRepository.save(bio);

    var frequentDestinations = mapCityIdsToNames(bio.frequentDestinationIds());
    var view = BioView.of(bio, frequentDestinations);
    return view;
  }

  @Override
  public BioView update(Bio.Partial updates) {
    var userId = auth.getContext().id();
    var original = bioRepository.findByUserId(userId)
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
