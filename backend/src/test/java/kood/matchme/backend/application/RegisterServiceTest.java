package kood.matchme.backend.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kood.matchme.backend.application.port.out.auth.PasswordPort;
import kood.matchme.backend.application.port.out.auth.RegisterPort;
import kood.matchme.backend.application.service.RegisterService;
import kood.matchme.backend.domain.exception.EmailTaken;
import kood.matchme.backend.domain.model.valueobject.Email;

@ExtendWith(MockitoExtension.class)
class RegisterServiceTest {

  @Mock
  PasswordPort passwordPort;
  @Mock
  RegisterPort registerPort;

  @InjectMocks
  RegisterService registerService;

  @Test
  void register_Ok() {
    var email = new Email("foo_address");
    var password = "1234";

    when(registerPort.isEmailAvailable(email))
        .thenReturn(true);

    assertDoesNotThrow(() -> {
      registerService.register(email, password);
    });
  }

  @Test
  void register_whenExistingEmail_throwsEmailTaken() {
    var email = new Email("address");
    var password = "1234";
    
    when(registerPort.isEmailAvailable(email))
        .thenThrow(EmailTaken.class);

    assertThrows(EmailTaken.class, () -> {
      registerService.register(email, password);
    });

    verifyNoInteractions(passwordPort);
  }

}
