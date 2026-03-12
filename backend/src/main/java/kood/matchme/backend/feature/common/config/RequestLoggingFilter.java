package kood.matchme.backend.feature.common.config;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.extern.slf4j.Slf4j;

/**
 * Simple logging filter that will log all incoming requests in following format
 * 
 * <pre>
 * GET /users/1234-abcd/profile -> UNAUTHENTICATED
 * 
 * POST /auth/register
 * 201 Created
 * 
 * PUT /me/bio -> /users/5678-dcba/bio
 * 200 Ok
 * </pre>
 */
@Component
@Slf4j
public class RequestLoggingFilter extends OncePerRequestFilter {

  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      HttpServletResponse response,
      FilterChain filterChain) throws ServletException, IOException {

    var path = request.getRequestURI();
    var method = request.getMethod();

    if (path.startsWith("/api/v1/me")) {
      var auth = SecurityContextHolder.getContext().getAuthentication();

      if (auth == null || !auth.isAuthenticated()) {
        log.info(method + " " + path + " -> " + "UNAUTHENTICATED");
      } else {
        var userId = auth.getPrincipal().toString();
        var newPath = path.replaceFirst("/me", "/users/" + userId);

        log.info(method + " " + path + " -> " + newPath);
        request.getRequestDispatcher(newPath).forward(request, response);
      }
    } else {
      log.info(method + " " + path);
      filterChain.doFilter(request, response);
    }

    log.info(response.getStatus() + " " + HttpStatus.valueOf(response.getStatus()).getReasonPhrase());
  }
}
