package kood.matchme.backend.application.port.in.user;

import java.util.List;

import kood.matchme.backend.domain.model.SeederResult;

public interface SeedUsersUseCase {
  List<SeederResult> seed(int amount);
  void purge();
}
