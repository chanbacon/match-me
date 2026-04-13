package kood.matchme.backend.infrastructure.web.resource;

import org.springframework.security.core.context.SecurityContextHolder;

import kood.matchme.backend.domain.exception.Unauthorized;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class Auth {

  public static Id<User> getId() {
    var auth = SecurityContextHolder.getContext().getAuthentication();

    if (auth == null || !auth.isAuthenticated())
      throw new Unauthorized();

    var userId = Id.<User>of(auth.getPrincipal().toString());
    return userId;
  }

}
