package kood.matchme.backend.infrastructure.adapter.persistence;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.out.AccountRepositoryPort;
import kood.matchme.backend.domain.model.Account;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Email;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.adapter.persistence.repository.AccountJpaRepository;
import kood.matchme.backend.infrastructure.mapper.domain.AccountMapper;

@Service
@RequiredArgsConstructor
public class AccountRepositoryAdapter implements AccountRepositoryPort {

  private final AccountJpaRepository accountRepository;
  private final AccountMapper accountMapper;

  @Override
  @Transactional
  public void save(Account account) {
    var accEntity = accountMapper.toEntity(account);
    accountRepository.save(accEntity);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Account> findByEmail(Email email) {
    return accountRepository.findByEmail(email.address())
        .map(accountMapper::toDomain);
  }

  @Override
  public Optional<Account> findByUserId(Id<User> callerId) {
    return accountRepository.findByUser_Id(callerId.id())
        .map(accountMapper::toDomain);
  }

}