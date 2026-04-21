package kood.matchme.backend.domain.model.view;

import java.net.URI;
import java.util.Optional;

import kood.matchme.backend.domain.model.*;
import kood.matchme.backend.domain.model.valueobject.Email;
import kood.matchme.backend.domain.model.valueobject.Id;

public sealed interface UserView {

  public record UserDetailsView(
      Id<User> id,
      String name,
      Email email,
      URI profilePictureUri,
      Optional<Id<Bio>> bioId,
      Optional<Id<Profile>> profileId,
      Optional<Id<Preference>> preferenceId) implements UserView {

    public static UserDetailsView of(User user, Email email) {
      return new UserDetailsView(
          user.id(),
          user.name(),
          email,
          user.profilePictureUri(),
          user.bioId(),
          user.profileId(),
          user.preferenceId());
    }
  }

  public record UserFriendView(
      Id<User> id,
      String name,
      URI profilePictureUri,
      Optional<Id<Profile>> profileId) implements UserView {

    public static UserFriendView of(User user) {
      return new UserFriendView(
          user.id(),
          user.name(),
          user.profilePictureUri(),
          user.profileId());
    }
  }

  public record UserPublicView(
      Id<User> id,
      String name,
      URI profilePictureUri) implements UserView {

    public static UserPublicView of(User user) {
      return new UserPublicView(
          user.id(),
          user.name(),
          user.profilePictureUri());
    }
  }

}
