package kood.matchme.backend.infrastructure.web.resource.user;

import java.io.IOException;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.UnsupportedMediaTypeStatusException;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import kood.matchme.backend.application.port.in.user.UserQueryUseCase;
import kood.matchme.backend.application.port.in.user.UserUpdateUseCase;
import kood.matchme.backend.application.service.ProfilePictureService;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.exception.UploadFailed;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.view.UserView.UserDetailsView;
import kood.matchme.backend.infrastructure.mapper.domain.UserMapper;
import kood.matchme.backend.infrastructure.web.exception.InvalidPropertyValue;
import kood.matchme.backend.infrastructure.web.resource.Auth;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class UserController {

  private final ProfilePictureService profilePictureService;
  private final UserQueryUseCase userQueryService;
  private final UserUpdateUseCase userUpdateUseCase;
  private final UserMapper mapper;

  private static final Set<MediaType> ALLOWED_CONTENT_TYPES = List.of(
      "png", "jpeg", "gif", "webp", "avif").stream()
      .map(type -> MediaType.parseMediaType("image/" + type))
      .collect(Collectors.toSet());

  @GetMapping("/{id}")
  public ResponseEntity<UserResponse> get(
      @PathVariable String id) {
    var callerId = Auth.getId();
    var user = userQueryService.byId(callerId, Id.of(id));
    var dto = mapper.toDto(user);
    return ResponseEntity.ok(dto);
  }

  @PatchMapping("/{userId}")
  public ResponseEntity<UserResponse> patch(
      @PathVariable String userId,
      @RequestBody UpdateUsernameRequest body) {
    var callerId = Auth.getId();
    var partial = new User.Partial(Optional.ofNullable(body.name()), Optional.empty());
    var user = userUpdateUseCase.update(callerId, partial);
    var dto = mapper.toDto(user);
    return ResponseEntity.ok(dto);
  }

  @PostMapping("/{userId}/profilePicture")
  @PreAuthorize("#userId == authentication.principal")
  public ResponseEntity<URI> postPicture(
      @PathVariable String userId,
      @RequestParam("file") MultipartFile file) {

    var callerId = Auth.getId();
    var contentType = file.getContentType();
    var type = Optional.ofNullable(contentType)
        .map(MediaType::parseMediaType);
    if (type.isEmpty() || !ALLOWED_CONTENT_TYPES.contains(type.get())) {
      throw new UnsupportedMediaTypeStatusException(type.orElse(null), List.copyOf(ALLOWED_CONTENT_TYPES));
    }

    var parts = Arrays.asList(file.getOriginalFilename().split("\\."));
    if (parts.size() < 2)
      throw new InvalidPropertyValue("Filename should contain file extension");

    var name = parts.get(parts.size() - 2);
    var extension = parts.getLast();

    try {
      var uri = profilePictureService.update(callerId, file.getInputStream(), name, extension);
      return ResponseEntity.ok(uri);

    } catch (IOException ex) {
      throw new UploadFailed("Image upload failed. " + ex.getMessage());
    }
  }

  @DeleteMapping("/{userId}/profilePicture")
  @PreAuthorize("#userId == authentication.principal")
  public ResponseEntity<String> deletePicture(
      @PathVariable String userId) {

    var callerId = Auth.getId();
    profilePictureService.delete(callerId);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{userId}/profilePicture")
  @PreAuthorize("#userId == authentication.principal")
  public void getPicture(
      @PathVariable String userId,
      HttpServletResponse response) throws IOException {

    var callerId = Auth.getId();
    var user = userQueryService.byId(callerId, Id.of(userId));
    if (user instanceof UserDetailsView view) {
      response.sendRedirect("/api/images/" + view.profilePictureUri());
    } else {
      throw new NotFound("User");
    }
  }
}
