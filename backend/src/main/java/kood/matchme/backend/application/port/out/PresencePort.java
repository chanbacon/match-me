package kood.matchme.backend.application.port.out;

import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface PresencePort {
  void notifyFriend(Id<User> initiatorId, Id<User> acceptorId);
}
