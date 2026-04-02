package kood.matchme.backend.infrastructure.web.resource.user;

import java.io.IOException;
import java.net.URI;
import java.util.Arrays;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.in.user.UserQueryUseCase;
import kood.matchme.backend.application.service.ProfilePictureService;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.exception.UploadFailed;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.view.UserView.UserDetailsView;
import kood.matchme.backend.infrastructure.mapper.domain.UserMapper;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class UserController {

  private final ProfilePictureService profilePictureService;
  private final UserQueryUseCase userQueryService;
  private final UserMapper mapper;

  @GetMapping("/{id}")
  public ResponseEntity<UserResponse> get(
      @PathVariable String id) {
    var user = userQueryService.byId(Id.of(id));
    var dto = mapper.toDto(user);
    return ResponseEntity.ok(dto);
  }

  @PostMapping("/{userId}/profilePicture")
  @PreAuthorize("#userId == authentication.principal")
  public ResponseEntity<URI> postPicture(
      @PathVariable String userId,
      @RequestParam("file") MultipartFile file) {

    var parts = Arrays.asList(file.getOriginalFilename().split("\\."));
    var name = parts.get(parts.size() - 2);
    var extension = parts.getLast();

    try {
      var uri = profilePictureService.update(file.getInputStream(), name, extension);
      return ResponseEntity.ok(uri);

    } catch (IOException ex) {
      throw new UploadFailed("Image upload failed. " + ex.getMessage());
    }
  }

  @DeleteMapping("/{userId}/profilePicture")
  @PreAuthorize("#userId == authentication.principal")
  public ResponseEntity<String> deletePicture(
      @PathVariable String userId) {

    profilePictureService.delete();
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{userId}/profilePicture")
  @PreAuthorize("#userId == authentication.principal")
  public void getPicture(
      @PathVariable String userId,
      HttpServletResponse response) throws IOException {

    var user = userQueryService.byId(Id.of(userId));
    if (user instanceof UserDetailsView view) {
      response.sendRedirect("/api/images/" + view.profilePictureUri());
    } else {
      throw new NotFound("User");
    }
  }
}
