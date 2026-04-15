package kood.matchme.backend.infrastructure.adapter.persistence.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import kood.matchme.backend.infrastructure.adapter.persistence.entity.MessageEntity;

public interface MessageJpaRepository extends JpaRepository<MessageEntity, UUID> {

  List<MessageEntity> findAllByChat_Id(UUID id, Pageable pageable);

}
