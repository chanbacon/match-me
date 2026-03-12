package kood.matchme.backend.feature.city.config.v1;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Forwards requests from <code>/cities</code> to
 * <code>/users/{id}/cities</code> where <code>id</code> is of the
 * authenticated user
 */
@Component
public class UserCityForwardFilter extends OncePerRequestFilter {

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    // TODO
    filterChain.doFilter(request, response);
  }

}