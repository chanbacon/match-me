package kood.matchme.backend.application.service;

import lombok.RequiredArgsConstructor;

import kood.matchme.backend.application.port.in.userdata.PreferenceUseCase;
import kood.matchme.backend.application.port.out.UserDataRepositoryPort;
import kood.matchme.backend.domain.exception.AlreadyExists;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.Preference;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

@DomainService
@RequiredArgsConstructor
public class PreferenceService implements PreferenceUseCase {

  private final UserDataRepositoryPort<Preference> repository;

  @Override
  public Preference get(Id<User> callerId) {
    return repository.findByUserId(callerId)
        .orElseThrow(() -> new NotFound("Preference"));
  }

  @Override
  public Preference create(Id<User> callerId, Preference.New newPreference) {
    var existing = repository.findByUserId(callerId);

    if (existing.isPresent())
      throw new AlreadyExists("Preference");

    var preference = new Preference(
        Id.random(),
        newPreference.radius(),
        newPreference.talkativeLevel(),
        newPreference.role(),
        newPreference.genders(),
        callerId);

    repository.save(preference);
    return preference;
  }

  @Override
  public Preference replace(Id<User> callerId, Preference.New newPreference) {
    var existing = repository.findByUserId(callerId);

    var preferenceId = existing.map(Preference::id)
        .orElse(Id.random());

    var preference = new Preference(
        preferenceId,
        newPreference.radius(),
        newPreference.talkativeLevel(),
        newPreference.role(),
        newPreference.genders(),
        callerId);

    repository.save(preference);
    return preference;
  }

  @Override
  public Preference update(Id<User> callerId, Preference.Partial updates) {
    var original = get(callerId);

    var preference = new Preference(
        original.id(),
        updates.radius().orElse(original.radius()),
        updates.talkativeLevel().orElse(original.talkativeLevel()),
        updates.role().orElse(original.role()),
        updates.genders().orElse(original.genders()),
        original.userId());

    repository.save(preference);
    return preference;
  }

}
