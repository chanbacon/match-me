package kood.matchme.backend.infrastructure.mapper.valueobject;

import java.util.Optional;

import org.mapstruct.Mapper;

import kood.matchme.backend.domain.model.valueobject.Email;

@Mapper(componentModel = "spring")
public interface EmailMapper {

  default String toString(Email email) {
    return email.address();
  }

  default Email toEmail(String address) {
    return new Email(address);
  }

  default Optional<Email> toOptional(String address) {
    return Optional.ofNullable(address)
        .map(this::toEmail);
  }

}
