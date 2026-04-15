package kood.matchme.backend.infrastructure.adapter.persistence;

import java.net.URI;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.out.auth.RegisterPort;
import kood.matchme.backend.domain.model.Account;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Email;
import kood.matchme.backend.infrastructure.adapter.persistence.repository.AccountJpaRepository;
import kood.matchme.backend.infrastructure.mapper.domain.AccountMapper;
import kood.matchme.backend.infrastructure.mapper.domain.UserMapper;

@Service
@RequiredArgsConstructor
public class RegisterAdapter implements RegisterPort {

  @PersistenceContext
  private EntityManager entityManager;

  private final AccountJpaRepository accountRepository;
  private final AccountMapper accountMapper;
  private final UserMapper userMapper;

  @Override
  @Transactional
  public void save(Account account, User user) {
    var accountEntity = accountMapper.toEntity(account);
    var userEntity = userMapper.toEntity(user);

    entityManager.persist(accountEntity);
    entityManager.persist(userEntity);
  }

  @Override
  @Transactional
  public void saveAll(List<Account> accounts, List<User> users) {
    for (var i = 0; i < accounts.size(); i++) {
      var accountEntity = accountMapper.toEntity(accounts.get(i));
      var userEntity = userMapper.toEntity(users.get(i));

      entityManager.persist(accountEntity);
      entityManager.persist(userEntity);
    }
  }

  @Override
  @Transactional(readOnly = true)
  public boolean isEmailAvailable(Email email) {
    return accountRepository.findByEmail(email.address()).isEmpty();
  }

  @Override
  public URI defaultPictureUri() {
    return URI.create("default.png");
  }

}
