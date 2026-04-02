package kood.matchme.backend.infrastructure.adapter.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.stereotype.Service;

import kood.matchme.backend.application.port.out.ImageRepositoryPort;
import kood.matchme.backend.domain.exception.UploadFailed;

@Service
public class ImageRepositoryAdapter implements ImageRepositoryPort {

  private final static Path IMAGE_DIR = Paths.get(System.getProperty("user.dir"), "images");

  @Override
  public URI store(InputStream stream, String filename, String extension) {
    var name = UUID.randomUUID().toString() + "." + extension;
    var path = IMAGE_DIR.resolve(name);
    try {
      Files.createDirectories(path);
      Files.copy(stream, path, StandardCopyOption.REPLACE_EXISTING);
      return URI.create(name);
    } catch (IOException ex) {
      throw new UploadFailed("Could not save image file. " + ex.getMessage());
    }
  }

  @Override
  public void delete(URI uri) {
    try {
      Files.delete(IMAGE_DIR.resolve(Path.of(uri.toString())));
    } catch (IOException ex) {
      throw new UploadFailed("Could not delete image file. " + ex.getMessage());
    }
  }

}
