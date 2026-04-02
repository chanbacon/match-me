package kood.matchme.backend.infrastructure.adapter.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import kood.matchme.backend.application.port.out.auth.AuthenticationPort;
import kood.matchme.backend.domain.exception.Unauthorized;
import kood.matchme.backend.domain.model.AuthContext;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

@Service
public class AuthContextAdapter implements AuthenticationPort {

  @Override
  public AuthContext getContext() {
    var auth = SecurityContextHolder.getContext().getAuthentication();

    if (auth == null || !auth.isAuthenticated())
      throw new Unauthorized();

    var userId = Id.<User>of(auth.getPrincipal().toString());
    var authContext = new AuthContext(userId);
    return authContext;
  }

}
