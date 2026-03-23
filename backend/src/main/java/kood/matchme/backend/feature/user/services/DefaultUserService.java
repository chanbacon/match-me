package kood.matchme.backend.feature.user.services;

import java.util.List;
import java.util.Random;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import kood.matchme.backend.feature.common.exceptions.ResourceNotFound;
import kood.matchme.backend.feature.user.dto.UserGet;
import kood.matchme.backend.feature.user.exceptions.*;
import kood.matchme.backend.feature.user.mappers.UserMapper;
import kood.matchme.backend.feature.user.model.User;
import kood.matchme.backend.feature.user.repository.UserRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class DefaultUserService implements UserService {

  private final UserRepository userRepository;
  private final UserMapper userMapper;

  @Transactional(readOnly = true)
  @Override
  public UserGet getById(String id) {
    var user = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFound("User does not exist"));
    return userMapper.toGet(user);
  }

  @Transactional
  @Override
  public UserGet create(String email, String passwordHash) throws EmailTakenException {
    if (userRepository.findByEmail(email).isPresent())
      throw new EmailTakenException(email);

    var user = new User(email, passwordHash);
    user.setName(generateName());
    var saved = userRepository.save(user);

    return userMapper.toGet(saved);
  }

  private static final List<String> firstNames = List.of(
      "Brave", "Stoic", "Jolly", "Mellow", "Quirky", "Humble", "Fierce", "Witty", "Zen", "Grumpy",
      "Cosmic", "Tiny", "Infinite", "Ancient", "Neon", "Frozen", "Hidden", "Astral", "Rapid", "Steady",
      "Crimson", "Velvet", "Rusty", "Silent", "Echoing", "Wild", "Golden", "Bitter", "Misty", "Polished");

  private static final List<String> lastNames = List.of(
      "Badger", "Falcon", "Octopus", "Mammoth", "Beetle", "Phoenix", "Gecko", "Raven", "Dolphin", "Lynx",
      "Nebula", "Glacier", "Canyon", "Summit", "Willow", "Meteor", "Comet", "Vortex", "Oasis", "Island",
      "Compass", "Anchor", "Lantern", "Gasket", "Marble", "Scepter", "Hammer", "Record", "Prism", "Engine");

  private static String generateName() {
    var rand = new Random();
    var firstName = firstNames.get(rand.nextInt(firstNames.size()));
    var lastName = lastNames.get(rand.nextInt(lastNames.size()));
    return firstName + " " + lastName;
  }

}
