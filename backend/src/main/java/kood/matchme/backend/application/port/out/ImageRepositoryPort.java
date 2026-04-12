package kood.matchme.backend.application.port.out;

import java.io.InputStream;
import java.net.URI;
import java.util.List;

public interface ImageRepositoryPort {
  /**
   * Uploads a new image and sets it as profile picture of authenticated user
   * 
   * @param stream    image bytes stream
   * @param filename  name of image file without extension
   * @param extension extension of image file without dot
   * 
   * @return URI of that image to access it
   */
  URI store(InputStream stream, String filename, String extension);

  /**
   * Returns all stored images
   */
  List<URI> findAll();

  /**
   * Sets profile picture of authenticated user to default one and deletes old
   * profile picture from storage
   */
  void delete(URI uri);
}
