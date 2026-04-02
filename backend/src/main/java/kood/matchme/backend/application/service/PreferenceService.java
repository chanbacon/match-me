package kood.matchme.backend.application.service;

import lombok.RequiredArgsConstructor;

import java.util.Optional;

import kood.matchme.backend.application.port.in.userdata.PreferenceUseCase;
import kood.matchme.backend.application.port.out.UserDataRepositoryPort;
import kood.matchme.backend.application.port.out.auth.AuthenticationPort;
import kood.matchme.backend.domain.exception.AlreadyExists;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.Preference;
import kood.matchme.backend.domain.model.valueobject.Id;

@DomainService
@RequiredArgsConstructor
public class PreferenceService implements PreferenceUseCase {

  private final UserDataRepositoryPort<Preference> repository;
  private final AuthenticationPort auth;

  private Optional<Preference> fetch() {
    var userId = auth.getContext().id();
    return repository.findByUserId(userId);
  }

  @Override
  public Preference get() {
    return fetch()
        .orElseThrow(() -> new NotFound("Preference"));
  }

  @Override
  public Preference create(Preference.New newPreference) {
    var userId = auth.getContext().id();
    var existing = repository.findByUserId(userId);

    if (existing.isPresent())
      throw new AlreadyExists("Preference");

    var preference = new Preference(
        Id.random(),
        newPreference.radius(),
        newPreference.talkativeLevel(),
        newPreference.role(),
        newPreference.genders(),
        userId);

    repository.save(preference);
    return preference;
  }

  @Override
  public Preference replace(Preference.New newPreference) {
    var userId = auth.getContext().id();
    var existing = repository.findByUserId(userId);

    var preferenceId = existing.map(Preference::id)
        .orElse(Id.random());

    var preference = new Preference(
        preferenceId,
        newPreference.radius(),
        newPreference.talkativeLevel(),
        newPreference.role(),
        newPreference.genders(),
        userId);

    repository.save(preference);
    return preference;
  }

  @Override
  public Preference update(Preference.Partial updates) {
    var original = get();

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
