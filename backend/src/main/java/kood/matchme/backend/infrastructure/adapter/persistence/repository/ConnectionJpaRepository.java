package kood.matchme.backend.infrastructure.adapter.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import kood.matchme.backend.infrastructure.adapter.persistence.entity.ConnectionEntity;

public interface ConnectionJpaRepository extends JpaRepository<ConnectionEntity, UUID> {

  @Query("SELECT c FROM ConnectionEntity c WHERE c.smallerId.id = :smallerId AND c.biggerId.id = :biggerId")
  Optional<ConnectionEntity> findByParticipantIds(UUID smallerId, UUID biggerId);

  @Query("""
      SELECT c FROM ConnectionEntity c WHERE (
        c.initiatedBy = 'Smaller' AND c.smallerId.id = :initiatorId AND c.biggerId.id = :receiverId
      ) OR (
        c.initiatedBy = 'Bigger' AND c.smallerId.id = :receiverId AND c.biggerId.id = :initiatorId
      )
      """)
  Optional<ConnectionEntity> findByInitiatorAndReceiverIds(UUID initiatorId, UUID receiverId);

  @Query("SELECT c FROM ConnectionEntity c WHERE c.smallerId.id = :userId OR c.biggerId.id = :userId")
  List<ConnectionEntity> findByParticipantId(UUID userId);

}
