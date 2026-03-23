package kood.matchme.backend.feature.preference.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import kood.matchme.backend.feature.common.exceptions.ResourceAlreadyExists;
import kood.matchme.backend.feature.common.exceptions.ResourceNotFound;
import kood.matchme.backend.feature.preference.dto.v1.*;
import kood.matchme.backend.feature.preference.mappers.PreferenceMapper;
import kood.matchme.backend.feature.preference.repository.PreferenceRepository;
import kood.matchme.backend.feature.user.model.User;
import kood.matchme.backend.feature.user.repository.UserRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class DefaultPreferenceService implements PreferenceService {

  private final UserRepository userRepository;
  private final PreferenceRepository preferenceRepository;
  private final PreferenceMapper preferenceMapper;

  @Transactional(readOnly = true)
  @Override
  public PreferenceGet getByUserId(String userId) {
    var user = getUser(userId);
    var preference = user.getPreference();

    if (preference == null)
      throw new ResourceNotFound("User does not have preference");

    var preferenceGet = preferenceMapper.get(preference);
    return preferenceGet;
  }

  @Transactional
  @Override
  public PreferenceGet create(String userId, PreferenceCreate preferenceCreate) {
    var user = getUser(userId);

    if (user.getPreference() != null)
      throw new ResourceAlreadyExists("User already has preference");

    var preference = preferenceMapper.create(preferenceCreate, user);
    preferenceRepository.save(preference);
    return preferenceMapper.get(preference);
  }

  @Transactional
  @Override
  public PreferenceGet replace(String userId, PreferenceCreate preferenceCreate) {
    var user = getUser(userId);
    var replaced = preferenceMapper.replace(user.getPreference(), preferenceCreate);
    preferenceRepository.save(replaced);
    return preferenceMapper.get(replaced);
  }

  @Transactional
  @Override
  public PreferenceGet update(String userId, PreferenceUpdate preferenceUpdate) {
    var user = getUser(userId);

    if (user.getPreference() == null)
      throw new ResourceNotFound("User does not have preference");

    var preference = user.getPreference();
    var updated = preferenceMapper.update(preference, preferenceUpdate);
    var saved = preferenceRepository.save(updated);
    return preferenceMapper.get(saved);
  }

  private User getUser(String userId) {
    return userRepository.findById(userId)
        .orElseThrow(() -> new ResourceNotFound("User does not exist"));
  }
}
