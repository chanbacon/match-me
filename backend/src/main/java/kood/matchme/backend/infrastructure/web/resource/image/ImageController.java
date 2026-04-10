package kood.matchme.backend.infrastructure.web.resource.image;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

import kood.matchme.backend.domain.exception.AccessDenied;
import kood.matchme.backend.domain.exception.NotFound;

@RestController
@RequestMapping("/api/images")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class ImageController {

  private static final Map<String, MediaType> EXTRA_MEDIA_TYPES = Map.of(
      "avif", MediaType.parseMediaType("image/avif"));

  @GetMapping("/{filename}")
  public ResponseEntity<Resource> get(
      @PathVariable String filename,
      Authentication auth) throws IOException {

    var baseDir = Path.of("images").toAbsolutePath();
    var path = baseDir.resolve(filename).normalize();

    if (!Files.exists(path) || !Files.isRegularFile(path))
      throw new NotFound("Image");

    var realFile = path.toRealPath();
    if (!realFile.startsWith(baseDir))
      throw new AccessDenied();

    var resource = new UrlResource(path.toUri());

    var mediaType = Optional.ofNullable(Files.probeContentType(path))
        .map(MediaType::parseMediaType)
        .orElseGet(() -> {
          var extention = path.toString().substring(path.toString().lastIndexOf(".") + 1).toLowerCase();
          return EXTRA_MEDIA_TYPES.getOrDefault(extention, MediaType.APPLICATION_OCTET_STREAM);
        });
    var contentLength = Files.size(realFile);

    return ResponseEntity.ok()
        .contentType(mediaType)
        .contentLength(contentLength)
        .body(resource);
  }

}
