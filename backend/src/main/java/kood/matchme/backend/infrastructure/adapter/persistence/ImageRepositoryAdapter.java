package kood.matchme.backend.infrastructure.adapter.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import kood.matchme.backend.application.port.out.ImageRepositoryPort;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.exception.UploadFailed;

@Slf4j
@Service
public class ImageRepositoryAdapter implements ImageRepositoryPort {

  public static final Path IMAGE_DIR = Paths.get(System.getProperty("user.dir"), "images");
  public static final String DEFAULT_IMAGE = "default.png";

  @Override
  public URI store(InputStream stream, String filename, String extension) {
    var name = UUID.randomUUID().toString() + "." + extension;
    var path = IMAGE_DIR.resolve(name);
    try {
      Files.createDirectories(IMAGE_DIR);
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
    } catch (NoSuchFileException ex) {
      throw new NotFound("Image file");
    } catch (IOException ex) {
      throw new RuntimeException(ex);
    }
  }

  @Override
  public List<URI> findAll() {
    List<URI> pictures;
    try {
      pictures = Files.list(IMAGE_DIR)
          .map(Path::getFileName)
          .map(Path::toString)
          .map(URI::create)
          .toList();
    } catch (IOException ex) {
      pictures = List.of(URI.create(DEFAULT_IMAGE));
      log.warn("Could not get list of images. " + ex.getMessage());
    }

    return pictures;
  }

}
