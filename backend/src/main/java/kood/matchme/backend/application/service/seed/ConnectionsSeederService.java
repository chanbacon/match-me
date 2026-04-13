package kood.matchme.backend.application.service.seed;

import lombok.RequiredArgsConstructor;
import lombok.experimental.ExtensionMethod;

import java.time.Instant;
import java.util.Optional;

import kood.matchme.backend.application.port.in.recommendation.RecommendationQueryUseCase;
import kood.matchme.backend.application.port.in.user.SeedConnectionsUseCase;
import kood.matchme.backend.application.port.out.ConnectionRepositoryPort;
import kood.matchme.backend.application.port.out.UserRepositoryPort;
import kood.matchme.backend.application.service.DomainService;
import kood.matchme.backend.domain.model.Connection;
import kood.matchme.backend.domain.model.enums.ConnectionStatus;
import kood.matchme.backend.domain.model.valueobject.Id;

@DomainService
@ExtensionMethod(RandomExtensions.class)
@RequiredArgsConstructor
public class ConnectionsSeederService implements SeedConnectionsUseCase {

  private final UserRepositoryPort userRepository;
  private final ConnectionRepositoryPort connectionRepository;
  private final RecommendationQueryUseCase recommendationService;

  @Override
  public void seed() {
    var users = userRepository.findAll();

    var connections = users.stream().map(u -> {
      var recommendations = recommendationService.get(u.id());
      var target = recommendations.random();

      var connection = new Connection(
          Id.random(),
          u.id(),
          target.userId(),
          ConnectionStatus.Accepted,
          Instant.now(),
          Optional.of(Instant.now()),
          Optional.empty());

      return connection;
    }).toList();

    connectionRepository.saveAll(connections);
  }

}
