package kood.matchme.backend.application.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.in.auth.RegistrationUseCase;
import kood.matchme.backend.application.port.out.auth.PasswordPort;
import kood.matchme.backend.application.port.out.auth.RegisterPort;
import kood.matchme.backend.domain.exception.EmailTaken;
import kood.matchme.backend.domain.model.Account;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Email;
import kood.matchme.backend.domain.model.valueobject.Id;

@DomainService
@RequiredArgsConstructor
public class RegisterService implements RegistrationUseCase {

  private final PasswordPort passwordEncoder;
  private final RegisterPort registerAdapter;

  public void register(Email email, String password) {
    var isEmailAvailable = registerAdapter.isEmailAvailable(email);

    if (!isEmailAvailable)
      throw new EmailTaken();

    var passwordHash = passwordEncoder.encode(password);

    Id<Account> accountId = Id.random();
    Id<User> userId = Id.random();

    var account = new Account(
        accountId,
        email,
        passwordHash,
        Instant.now(),
        Optional.empty(),
        userId);

    var name = generateName();
    var pictureUri = registerAdapter.defaultPictureUri();

    var user = new User(
        userId,
        name,
        pictureUri,
        accountId,
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        new ArrayList<>());

    registerAdapter.register(account, user);
  }

  private static final List<String> FIRST_NAMES = List.of(
      "Brave", "Stoic", "Jolly", "Mellow", "Quirky", "Humble", "Fierce", "Witty", "Zen", "Grumpy",
      "Cosmic", "Tiny", "Infinite", "Ancient", "Neon", "Frozen", "Hidden", "Astral", "Rapid", "Steady",
      "Crimson", "Velvet", "Rusty", "Silent", "Echoing", "Wild", "Golden", "Bitter", "Misty", "Polished");

  private static final List<String> LAST_NAMES = List.of(
      "Badger", "Falcon", "Octopus", "Mammoth", "Beetle", "Phoenix", "Gecko", "Raven", "Dolphin", "Lynx",
      "Nebula", "Glacier", "Canyon", "Summit", "Willow", "Meteor", "Comet", "Vortex", "Oasis", "Island",
      "Compass", "Anchor", "Lantern", "Gasket", "Marble", "Scepter", "Hammer", "Record", "Prism", "Engine");

  private static String generateName() {
    var rand = new Random();
    var firstName = FIRST_NAMES.get(rand.nextInt(FIRST_NAMES.size()));
    var lastName = LAST_NAMES.get(rand.nextInt(LAST_NAMES.size()));
    return firstName + " " + lastName;
  }

}
