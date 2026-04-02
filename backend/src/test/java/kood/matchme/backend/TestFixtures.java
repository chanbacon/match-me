package kood.matchme.backend;

import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Optional;

import kood.matchme.backend.domain.model.Account;
import kood.matchme.backend.domain.model.Connection;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.enums.ConnectionStatus;
import kood.matchme.backend.domain.model.valueobject.Email;
import kood.matchme.backend.domain.model.valueobject.Id;

public class TestFixtures {

  public static Account account(Email email, String passwordHash) {
    return new Account(
        Id.random(),
        email,
        passwordHash, Instant.now(),
        Optional.empty(),
        Id.random());

  }

  public static User user(String name) {
    return new User(
        Id.random(),
        name,
        URI.create("pic"),
        Id.random(),
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        new ArrayList<Id<Connection>>());
  }

  public static Connection connection(Id<User> initiatorId, Id<User> receiverId, ConnectionStatus status) {
    return new Connection(
        Id.random(),
        initiatorId,
        receiverId,
        status,
        Instant.now().minusSeconds(3600),
        status == ConnectionStatus.Accepted ? Optional.of(Instant.now()) : Optional.empty(),
        status == ConnectionStatus.Rejected ? Optional.of(Instant.now()) : Optional.empty());
  }

}
