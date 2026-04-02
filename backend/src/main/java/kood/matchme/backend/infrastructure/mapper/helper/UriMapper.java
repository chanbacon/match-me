package kood.matchme.backend.infrastructure.mapper.helper;

import java.net.URI;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UriMapper {

  default URI toUri(String uri) {
    return URI.create(uri);
  }

  default String toString(URI uri) {
    return uri.toString();
  }

}
