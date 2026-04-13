package kood.matchme.backend.application;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kood.matchme.backend.TestFixtures;
import kood.matchme.backend.application.port.out.ConnectionRepositoryPort;
import kood.matchme.backend.application.port.out.UserRepositoryPort;
import kood.matchme.backend.application.port.out.auth.AuthenticationPort;
import kood.matchme.backend.application.service.RecommendationService;
import kood.matchme.backend.application.service.UserQueryService;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.AuthContext;
import kood.matchme.backend.domain.model.enums.ConnectionStatus;
import kood.matchme.backend.domain.model.view.UserView.UserDetailsView;
import kood.matchme.backend.domain.model.view.UserView.UserFriendView;
import kood.matchme.backend.domain.model.view.UserView.UserPublicView;

@ExtendWith(MockitoExtension.class)
public class UserQueryServiceTest {

  @Mock
  AuthenticationPort authPort;
  @Mock
  UserRepositoryPort userRepo;
  @Mock
  ConnectionRepositoryPort connectionRepo;
  @Mock
  RecommendationService recommendationService;

  @InjectMocks
  UserQueryService service;

  @Test
  void byId_whenNoRights_throwsNotFound() {
    var user = TestFixtures.user("Me");
    var target = TestFixtures.user("They");

    when(authPort.getContext())
        .thenReturn(new AuthContext(user.id()));
    when(userRepo.findById(target.id()))
        .thenReturn(Optional.of(target));
    when(connectionRepo.findByParticipantIds(user.id(), target.id()))
        .thenReturn(Optional.empty());
    when(recommendationService.getMatchScoreBetween(user.id(), target.id()))
        .thenReturn(Optional.empty());

    assertThrows(NotFound.class, () -> {
      service.byId(target.id());
    });
  }

  @Test
  void byId_whenRecommended_returnsPublicView() {
    var user = TestFixtures.user("Me");
    var target = TestFixtures.user("They");

    when(authPort.getContext())
        .thenReturn(new AuthContext(user.id()));
    when(userRepo.findById(target.id()))
        .thenReturn(Optional.of(target));
    when(connectionRepo.findByParticipantIds(user.id(), target.id()))
        .thenReturn(Optional.empty());
    when(recommendationService.getMatchScoreBetween(user.id(), target.id()))
        .thenReturn(Optional.of(10.0));

    var result = assertDoesNotThrow(() -> {
      return service.byId(target.id());
    });

    assertInstanceOf(UserPublicView.class, result);

    var view = (UserPublicView) result;
    assertEquals(target.id(), view.id());
    assertEquals(target.name(), view.name());
    assertEquals(target.profilePictureUri(), view.profilePictureUri());
  }

  @Test
  void byId_whenConnected_returnsFriendView() {
    var user = TestFixtures.user("Me");
    var target = TestFixtures.user("They");
    var connection = TestFixtures.connection(user.id(), target.id(), ConnectionStatus.Accepted);

    when(authPort.getContext())
        .thenReturn(new AuthContext(user.id()));
    when(userRepo.findById(target.id()))
        .thenReturn(Optional.of(target));
    when(connectionRepo.findByParticipantIds(user.id(), target.id()))
        .thenReturn(Optional.of(connection));

    var result = assertDoesNotThrow(() -> {
      return service.byId(target.id());
    });

    assertInstanceOf(UserFriendView.class, result);

    var view = (UserFriendView) result;
    assertEquals(target.id(), view.id());
    assertEquals(target.name(), view.name());
    assertEquals(target.profilePictureUri(), view.profilePictureUri());
    assertEquals(target.profileId(), view.profileId());

    verifyNoInteractions(recommendationService);
  }

  @Test
  void byId_whenQueryingSelf_returnsFullView() {
    var user = TestFixtures.user("Me");

    when(authPort.getContext())
        .thenReturn(new AuthContext(user.id()));
    when(userRepo.findById(user.id()))
        .thenReturn(Optional.of(user));

    var result = assertDoesNotThrow(() -> {
      return service.byId(user.id());
    });

    assertInstanceOf(UserDetailsView.class, result);

    var view = (UserDetailsView) result;
    assertEquals(view.id(), view.id());
    assertEquals(view.name(), view.name());
    assertEquals(view.profilePictureUri(), view.profilePictureUri());
    assertEquals(view.profileId(), view.profileId());
    assertEquals(view.bioId(), view.bioId());
    assertEquals(view.preferenceId(), view.preferenceId());

    verifyNoInteractions(connectionRepo);
    verifyNoInteractions(recommendationService);
  }

}
