package kood.matchme.backend.feature.auth.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

import kood.matchme.backend.feature.auth.dto.v1.AuthResponse;
import kood.matchme.backend.feature.auth.exceptions.InvalidCredentialsException;
import kood.matchme.backend.feature.user.exceptions.EmailTakenException;
import kood.matchme.backend.feature.user.model.User;
import kood.matchme.backend.feature.user.repository.UserRepository;
import kood.matchme.backend.feature.user.services.UserService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DefaultAuthService implements AuthService {

  private final UserService userService;
  private final UserRepository userRepository;
  private final JwtService jwtService;
  private final PasswordEncoder passwordEncoder;

  @Transactional
  @Override
  public void register(String email, String password) throws EmailTakenException {
    var passwordHash = passwordEncoder.encode(password);
    userService.create(email, passwordHash);
  }

  @Transactional
  @Override
  public AuthResponse login(String email, String password) throws InvalidCredentialsException {
    return userRepository.findByEmail(email)
        .filter(u -> passwordEncoder.matches(password, u.getPasswordHash()))
        .map(User::getId)
        .map(jwtService::generateAccessToken)
        .map(AuthResponse::new)
        .orElseThrow(InvalidCredentialsException::new);
  }

}
