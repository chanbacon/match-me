package kood.matchme.backend.infrastructure.mapper.domain;

import java.util.UUID;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.view.UserView;
import kood.matchme.backend.infrastructure.adapter.persistence.entity.UserEntity;
import kood.matchme.backend.infrastructure.mapper.MappingConfig;
import kood.matchme.backend.infrastructure.web.resource.user.UserResponse;

@Mapper(config = MappingConfig.class)
public interface UserMapper {

  @Mapping(target = "account", source = "accountId")
  @Mapping(target = "bio", source = "bioId")
  @Mapping(target = "profile", source = "profileId")
  @Mapping(target = "preference", source = "preferenceId")
  @Mapping(target = "connections", ignore = true)
  @Mapping(target = "chats", ignore = true)
  UserEntity toEntity(User user);

  User toDomain(UserEntity entity);

  default Id<User> toId(UUID id) {
    return new Id<>(id);
  }

  default UserResponse toDto(UserView user) {
    return switch (user) {
      case UserView.UserPublicView v -> toDto(v);
      case UserView.UserFriendView v -> toDto(v);
      case UserView.UserDetailsView v -> toDto(v);
    };
  }

  UserResponse.UserPublicView toDto(UserView.UserPublicView view);

  UserResponse.UserFriendView toDto(UserView.UserFriendView view);

  UserResponse.UserDetailsView toDto(UserView.UserDetailsView view);
}
