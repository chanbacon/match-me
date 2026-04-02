package kood.matchme.backend.infrastructure.adapter.security;

import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import kood.matchme.backend.application.port.out.auth.PasswordPort;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BcryptPasswordAdapter implements PasswordPort {

  private final PasswordEncoder encoder;

  @Override
  public String encode(String rawPassword) {
    return encoder.encode(rawPassword);
  }

  @Override
  public boolean matches(String rawPassword, String passwordHash) {
    return encoder.matches(rawPassword, passwordHash);
  }

  @Bean
  public static PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

}
