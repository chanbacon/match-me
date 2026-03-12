package kood.matchme.backend.feature.connection.config.v1;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Forwards requests from <code>/connections</code> to
 * <code>/users/{id}/connections</code> where <code>id</code> is of the
 * authenticated user
 */
@Component
public class UserConnectionForwardFilter extends OncePerRequestFilter {

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    // TODO
    filterChain.doFilter(request, response);
  }

}