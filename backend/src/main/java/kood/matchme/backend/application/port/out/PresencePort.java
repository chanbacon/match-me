package kood.matchme.backend.application.port.out;

import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface PresencePort {
  void notifyOther(Id<User> whoToNotify, Id<User> aboutWhosePresence);
}
