package kood.matchme.backend.infrastructure.web.resource.image;

import java.nio.file.Path;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/images")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class ImageController {

  @GetMapping("/{filename}")
  public ResponseEntity<Resource> get(
      @PathVariable String filename,
      Authentication auth) {
   
    var resource = new FileSystemResource(Path.of("images", filename));

    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
        .contentType(MediaType.IMAGE_PNG)
        .body(resource);
  }

}
