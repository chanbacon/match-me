package kood.matchme.backend.application.service;

import lombok.RequiredArgsConstructor;

import kood.matchme.backend.application.port.in.auth.LoginUseCase;
import kood.matchme.backend.application.port.out.AccountRepositoryPort;
import kood.matchme.backend.application.port.out.auth.JwtPort;
import kood.matchme.backend.application.port.out.auth.PasswordPort;
import kood.matchme.backend.domain.exception.InvalidCredentials;
import kood.matchme.backend.domain.model.valueobject.Email;

@DomainService
@RequiredArgsConstructor
public class LoginService implements LoginUseCase {

  private final PasswordPort passwordEncoder;
  private final AccountRepositoryPort accountRepository;
  private final JwtPort jwtService;

  public String login(Email email, String password) {
    var account = accountRepository.findByEmail(email)
        .orElseThrow(InvalidCredentials::new);

    var isPasswordCorrect = passwordEncoder.matches(password, account.passwordHash());

    if (!isPasswordCorrect)
      throw new InvalidCredentials();

    return jwtService.generateAccessToken(account.userId().toString());
  }

}
