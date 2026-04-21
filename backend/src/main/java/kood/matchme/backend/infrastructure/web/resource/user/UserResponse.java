package kood.matchme.backend.infrastructure.web.resource.user;

public sealed interface UserResponse {

  record UserPublicView(
      String id,
      String name,
      String profilePictureUri) implements UserResponse {
  }

  record UserFriendView(
      String id,
      String name,
      String profilePictureUri,
      String profileId) implements UserResponse {
  }

  record UserDetailsView(
      String id,
      String name,
      String email,
      String profilePictureUri,
      String bioId,
      String profileId,
      String preferenceId) implements UserResponse {
  }

}
