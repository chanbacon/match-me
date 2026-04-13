package kood.matchme.backend.infrastructure.web.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.in.auth.LoginUseCase;
import kood.matchme.backend.application.port.in.auth.RegistrationUseCase;
import kood.matchme.backend.domain.model.valueobject.Email;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

  private final LoginUseCase loginPort;
  private final RegistrationUseCase registerPort;

  @PostMapping("/register")
  public ResponseEntity<AuthResponse> register(
      @Valid @RequestBody AuthRequest registerData) {

    var email = registerData.email().toLowerCase();
    var password = registerData.password();

    registerPort.register(new Email(email), password);

    return ResponseEntity
        .status(HttpStatus.CREATED)
        .build();
  }

  @PostMapping("/login")
  public ResponseEntity<AuthResponse> login(
      @Valid @RequestBody AuthRequest loginData) {

    var email = loginData.email();
    var password = loginData.password();

    var jwt = loginPort.login(new Email(email), password);

    var authResponse = new AuthResponse(jwt);
    return ResponseEntity
        .status(HttpStatus.OK)
        .body(authResponse);
  }

}