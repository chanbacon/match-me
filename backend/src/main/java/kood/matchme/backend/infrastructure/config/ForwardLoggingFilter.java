package kood.matchme.backend.infrastructure.config;

import java.io.IOException;
import java.util.Set;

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
 * Simple logging and redirection filter that will log all incoming requests in
 * following format:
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
 * 
 * HMM: Doesn't adhere to Single Responsibility because I didn't have enough
 * time to work out how to separate logging while having urls both before and
 * after redirection
 */
@Component
@Slf4j
public class ForwardLoggingFilter extends OncePerRequestFilter {

  private static final String API_PREFIX = "/api";

  // resources that require authentication
  private static final Set<String> PROTECTED_RESOURCES = Set.of(
      "/recommendations",
      "/connections",
      "/preference",
      "/bio",
      "/profile",
      "/chats");

  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      HttpServletResponse response,
      FilterChain filterChain) throws ServletException, IOException {

    String path = request.getRequestURI();
    String method = request.getMethod();
    String newPath = null;

    log.info(path);

    if (path.startsWith(API_PREFIX + "/me")) {
      newPath = resolveProtectedPath(path, "/me", "");

    } else {
      for (var resource : PROTECTED_RESOURCES) {
        if (path.startsWith(API_PREFIX + resource)) {
          newPath = resolveProtectedPath(path, resource, resource);
          break;
        }
      }
    }

    if (newPath == null) {
      log.info("{} {}", method, path);
      filterChain.doFilter(request, response);

    } else if (newPath.equals("UNAUTHENTICATED")) {
      log.info("{} {} -> UNAUTHENTICATED", method, path);
      response.sendError(HttpServletResponse.SC_UNAUTHORIZED);

    } else {
      log.info("{} {} -> {}", method, path, newPath);
      request.getRequestDispatcher(newPath).forward(request, response);
    }

    log.info("{} {}", response.getStatus(), HttpStatus.valueOf(response.getStatus()).getReasonPhrase());
  }

  /**
   * /<match> -> /users/{id}/<replacement>
   */
  private String resolveProtectedPath(String originalPath, String match, String replacement) {
    var auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !auth.isAuthenticated())
      return "UNAUTHENTICATED";

    String userId = auth.getPrincipal().toString();
    String targetPrefix = API_PREFIX + "/users/" + userId + replacement;
    return originalPath.replaceFirst(API_PREFIX + match, targetPrefix);
  }

}