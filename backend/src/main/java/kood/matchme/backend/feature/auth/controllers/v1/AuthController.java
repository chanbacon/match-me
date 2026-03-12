package kood.matchme.backend.feature.auth.controllers.v1;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import kood.matchme.backend.feature.auth.dto.v1.*;
import kood.matchme.backend.feature.auth.exceptions.InvalidCredentialsException;
import kood.matchme.backend.feature.auth.services.AuthService;
import kood.matchme.backend.feature.user.exceptions.EmailTakenException;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

  private final AuthService authService;

  /**
   * Register a new user using their email and password
   * 
   * @throws EmailTakenException
   */
  @PostMapping("/register")
  public ResponseEntity<AuthResponse> register(
      @Valid @RequestBody AuthRequest registerData)
      throws EmailTakenException {

    var email = registerData.getEmail();
    var password = registerData.getPassword();

    authService.register(email, password);

    return ResponseEntity
        .status(HttpStatus.CREATED)
        .build();
  }

  /**
   * Logs in a user using their email and password
   * 
   * @return signed JWT with user id inside
   * @throws InvalidCredentialsException
   */
  @PostMapping("/login")
  public ResponseEntity<AuthResponse> login(
      @Valid @RequestBody AuthRequest loginData)
      throws InvalidCredentialsException {

    var email = loginData.getEmail();
    var password = loginData.getPassword();

    var authResult = authService.login(email, password);

    return ResponseEntity
        .status(HttpStatus.OK)
        .body(authResult);
  }

}