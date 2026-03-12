package kood.matchme.backend.feature.profile.services;

import java.beans.Transient;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import kood.matchme.backend.feature.common.exceptions.ResourceAlreadyExists;
import kood.matchme.backend.feature.common.exceptions.ResourceNotFound;
import kood.matchme.backend.feature.profile.dto.v1.*;
import kood.matchme.backend.feature.profile.mappers.ProfileMapper;
import kood.matchme.backend.feature.profile.repository.ProfileRepository;
import kood.matchme.backend.feature.user.model.User;
import kood.matchme.backend.feature.user.repository.UserRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class DefaultProfileService implements ProfileService {

  private final UserRepository userRepository;
  private final ProfileRepository profileRepository;
  private final ProfileMapper profileMapper;

  @Transient
  @Override
  public ProfileGet getByUserId(String userId) {
    var user = getUser(userId);
    var profile = user.getProfile();

    if (profile == null)
      throw new ResourceNotFound("User does not have profile");

    var profileGet = profileMapper.get(profile);
    return profileGet;
  }

  @Transactional
  @Override
  public ProfileGet create(String userId, ProfileCreate profileCreate) {
    var user = getUser(userId);

    if (user.getProfile() != null)
      throw new ResourceAlreadyExists("User already has profile");

    var profile = profileMapper.create(profileCreate, user);
    profileRepository.save(profile);
    return profileMapper.get(profile);
  }

  @Transactional
  @Override
  public ProfileGet replace(String userId, ProfileCreate profileCreate) {
    var user = getUser(userId);
    var replaced = profileMapper.replace(user.getProfile(), profileCreate);
    profileRepository.save(replaced);
    return profileMapper.get(replaced);
  }

  @Transactional
  @Override
  public ProfileGet update(String userId, ProfileUpdate profileUpdate) {
    var user = getUser(userId);

    if (user.getProfile() == null)
      throw new ResourceNotFound("User does not have profile");

    var profile = user.getProfile();
    var updated = profileMapper.update(profile, profileUpdate);
    var saved = profileRepository.save(updated);
    return profileMapper.get(saved);
  }

  private User getUser(String userId) {
    return userRepository.findById(userId)
        .orElseThrow(() -> new ResourceNotFound("User does not exist"));
  }
}
