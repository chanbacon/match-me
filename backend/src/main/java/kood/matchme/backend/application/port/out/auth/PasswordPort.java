package kood.matchme.backend.application.port.out.auth;

public interface PasswordPort {
  /**
   * Encodes a password
   */
  String encode(String rawPassword);

  /**
   * Checks if password matches its encoded version
   */
  boolean matches(String rawPassword, String passwordHash);
}
