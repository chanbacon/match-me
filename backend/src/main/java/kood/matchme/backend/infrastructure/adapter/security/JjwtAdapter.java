package kood.matchme.backend.infrastructure.adapter.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import kood.matchme.backend.application.port.out.auth.JwtPort;

@Service
public class JjwtAdapter implements JwtPort {

  private final int ACCESS_DURATION_MS;
  private final SecretKey KEY;

  public JjwtAdapter(
      @Value("${jwt.secret}") String jwtSecret,
      @Value("${jwt.accessTokenDurationMinutes}") int jwtAccessTokenDurationMinutes) {
    KEY = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    ACCESS_DURATION_MS = 1000 * 60 * jwtAccessTokenDurationMinutes;
  }

  public String generateAccessToken(String subject) {
    return Jwts.builder()
        .subject(subject)
        .issuedAt(new Date(System.currentTimeMillis()))
        .expiration(new Date(System.currentTimeMillis() + ACCESS_DURATION_MS))
        .signWith(KEY)
        .compact();
  }

  public boolean isTokenValid(String token, String subject) {
    return !isTokenExpired(token) && subject.equals(extractSubject(token));
  }

  public String extractSubject(String token) {
    return parseClaims(token)
        .getSubject();
  }

  public Instant extractExpiration(String token) {
    return parseClaims(token)
        .getExpiration()
        .toInstant();
  }

  public boolean isTokenExpired(String token) {
    return parseClaims(token)
        .getExpiration()
        .before(new Date());
  }

  private Claims parseClaims(String token) {
    return Jwts.parser()
        .verifyWith(KEY)
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }

}
