package kood.matchme.backend.feature.bio.services;

import java.beans.Transient;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import kood.matchme.backend.feature.common.exceptions.ResourceAlreadyExists;
import kood.matchme.backend.feature.common.exceptions.ResourceNotFound;
import kood.matchme.backend.feature.bio.dto.v1.*;
import kood.matchme.backend.feature.bio.mappers.BioMapper;
import kood.matchme.backend.feature.bio.repository.BioRepository;
import kood.matchme.backend.feature.user.model.User;
import kood.matchme.backend.feature.user.repository.UserRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class DefaultBioService implements BioService {

  private final UserRepository userRepository;
  private final BioRepository bioRepository;
  private final BioMapper bioMapper;

  @Transient
  @Override
  public BioGet getByUserId(String userId) {
    var user = getUser(userId);
    var bio = user.getBio();

    if (bio == null)
      throw new ResourceNotFound("User does not have bio");

    var bioGet = bioMapper.get(bio);
    return bioGet;
  }

  @Transactional
  @Override
  public BioGet create(String userId, BioCreate bioCreate) {
    var user = getUser(userId);

    if (user.getBio() != null)
      throw new ResourceAlreadyExists("User already has bio");

    var bio = bioMapper.create(bioCreate, user);
    bioRepository.save(bio);
    return bioMapper.get(bio);
  }

  @Transactional
  @Override
  public BioGet replace(String userId, BioCreate bioCreate) {
    var user = getUser(userId);
    var replaced = bioMapper.replace(user.getBio(), bioCreate);
    bioRepository.save(replaced);
    return bioMapper.get(replaced);
  }

  @Transactional
  @Override
  public BioGet update(String userId, BioUpdate bioUpdate) {
    var user = getUser(userId);

    if (user.getBio() == null)
      throw new ResourceNotFound("User does not have bio");

    var bio = user.getBio();
    var updated = bioMapper.update(bio, bioUpdate);
    var saved = bioRepository.save(updated);
    return bioMapper.get(saved);
  }

  private User getUser(String userId) {
    return userRepository.findById(userId)
        .orElseThrow(() -> new ResourceNotFound("User does not exist"));
  }
}
