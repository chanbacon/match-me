package kood.matchme.backend.infrastructure.mapper.domain;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import kood.matchme.backend.domain.model.Account;
import kood.matchme.backend.infrastructure.adapter.persistence.entity.AccountEntity;
import kood.matchme.backend.infrastructure.mapper.MappingConfig;

@Mapper(config = MappingConfig.class)
public interface AccountMapper {

  @Mapping(target = "user", source = "userId")
  AccountEntity toEntity(Account entity);

  Account toDomain(AccountEntity entity);

}
