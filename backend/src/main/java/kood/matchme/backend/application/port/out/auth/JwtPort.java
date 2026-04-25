package kood.matchme.backend.application.port.out.auth;

import java.time.Instant;

/**
 * JWT manipulation
 */
public interface JwtPort {
  /**
   * Generates new access token with provided subject value
   * 
   * @param subject value to store inside of token
   */
  public String generateAccessToken(String subject);

  /**
   * Extracts subject value from the token
   */
  public String extractSubject(String token);

  /**
   * Extracts expiration value from the token
   */
  public Instant extractExpiration(String token);

  /**
   * Returns if token is not expired and its subject matches provided value
   * 
   * @param token   JWT token
   * @param subject value that must be equal to token's subject
   */
  public boolean isTokenValid(String token, String subject);

  /**
   * Returns if token is expired
   */
  public boolean isTokenExpired(String token);
}
