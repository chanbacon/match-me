package kood.matchme.backend.application.port.out.auth;

import kood.matchme.backend.domain.model.AuthContext;

public interface AuthenticationPort {
  /**
   * Returns information about authenticated user
   */
  AuthContext getContext();
}
