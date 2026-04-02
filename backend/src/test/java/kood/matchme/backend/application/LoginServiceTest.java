package kood.matchme.backend.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kood.matchme.backend.application.port.out.AccountRepositoryPort;
import kood.matchme.backend.application.port.out.auth.JwtPort;
import kood.matchme.backend.application.port.out.auth.PasswordPort;
import kood.matchme.backend.application.service.LoginService;
import kood.matchme.backend.domain.exception.InvalidCredentials;
import kood.matchme.backend.domain.model.Account;
import kood.matchme.backend.domain.model.valueobject.Email;
import kood.matchme.backend.domain.model.valueobject.Id;

@ExtendWith(MockitoExtension.class)
public class LoginServiceTest {

  @Mock
  AccountRepositoryPort accountRepository;
  @Mock
  PasswordPort passwordPort;
  @Mock
  JwtPort jwtPort;

  @InjectMocks
  LoginService service;

  @Test
  void login_whenValidCredentials_ok() {
    var email = new Email("foo_address");
    var password = "foo_password";
    var hash = "hashed-foo_password";
    var token = "access-token";

    var account = new Account(
        Id.random(), email, hash,
        Instant.now(), Optional.empty(),
        Id.random());

    when(accountRepository.findByEmail(email))
        .thenReturn(Optional.of(account));
    when(passwordPort.matches(password, hash))
        .thenReturn(true);
    when(jwtPort.generateAccessToken(account.userId().toString()))
        .thenReturn(token);

    var result = service.login(email, password);

    assertEquals(result, token);
  }

  @Test
  void login_whenInvalidEmail_throwsInvalidCredentials() {
    var email = new Email("bar_address");
    var password = "bar_password";

    when(accountRepository.findByEmail(email))
        .thenReturn(Optional.empty());

    assertThrows(InvalidCredentials.class,
        () -> service.login(email, password));

    verifyNoInteractions(jwtPort);
    verifyNoInteractions(passwordPort);
  }

  @Test
  void login_whenInvalidPassoword_throwsInvalidCredentials() {
    var email = new Email("foo_address");
    var password = "bar_password";
    var hash = "hashed-bar_password";

    var account = new Account(
        Id.random(), email, hash,
        Instant.now(), Optional.empty(),
        Id.random());

    when(accountRepository.findByEmail(email))
        .thenReturn(Optional.of(account));
    when(passwordPort.matches(password, hash))
        .thenReturn(false);

    assertThrows(InvalidCredentials.class,
        () -> service.login(email, password));

    verifyNoInteractions(jwtPort);
  }

}
