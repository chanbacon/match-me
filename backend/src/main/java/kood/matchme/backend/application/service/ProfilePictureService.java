package kood.matchme.backend.application.service;

import java.io.InputStream;
import java.net.URI;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import kood.matchme.backend.application.port.in.user.UpdateProfilePictureUseCase;
import kood.matchme.backend.application.port.out.ImageRepositoryPort;
import kood.matchme.backend.application.port.out.UserRepositoryPort;
import kood.matchme.backend.application.port.out.auth.AuthenticationPort;
import kood.matchme.backend.application.port.out.auth.RegisterPort;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.exception.UploadFailed;
import kood.matchme.backend.domain.model.User;

@Slf4j
@DomainService
@RequiredArgsConstructor
public class ProfilePictureService implements UpdateProfilePictureUseCase {

  private final AuthenticationPort authPort;
  private final ImageRepositoryPort imageRepository;
  private final UserRepositoryPort userRepository;
  private final UserUpdateService userUpdateService;
  private final RegisterPort registerService;

  @Override
  public URI update(InputStream stream, String filename, String extension) {
    var userId = authPort.getContext().id();
    var user = userRepository.findById(userId)
        .orElseThrow(() -> new NotFound("User"));

    var newUri = imageRepository.store(stream, filename, extension);
    var oldUri = user.profilePictureUri();
    var defaultUri = registerService.defaultPictureUri();

    userUpdateService.update(new User.Partial(Optional.empty(), Optional.of(newUri)));

    // delete old picture from disk
    if (!oldUri.equals(defaultUri)) {
      try {
        imageRepository.delete(oldUri);
      } catch (UploadFailed ex) {
        log.warn("Failed to delete old user picture. " + ex.getMessage());
        ex.printStackTrace();
      }
    }

    return newUri;
  }

  @Override
  public void delete() {
    var userId = authPort.getContext().id();
    var user = userRepository.findById(userId)
        .orElseThrow(() -> new NotFound("User"));

    var uri = user.profilePictureUri();
    var defaultPictureUri = registerService.defaultPictureUri();

    if (!uri.equals(defaultPictureUri)) {
      try {
        imageRepository.delete(uri);
      } catch (UploadFailed ex) {
        log.warn("Failed to delete old user picture");
        ex.printStackTrace();
      }
    }

    userUpdateService.update(new User.Partial(Optional.empty(), Optional.of(defaultPictureUri)));
  }

}
