package kood.matchme.backend.infrastructure.adapter.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import kood.matchme.backend.infrastructure.adapter.persistence.entity.ChatEntity;

public interface ChatJpaRepository extends JpaRepository<ChatEntity, UUID> {

  @Query("SELECT c FROM ChatEntity c WHERE c.smallerUser.id = :smallerId AND c.biggerUser.id = :biggerId")
  Optional<ChatEntity> findByParticipantIds(UUID smallerId, UUID biggerId);

  @Query("SELECT c FROM ChatEntity c WHERE c.smallerUser.id = :userId OR c.biggerUser.id = :userId")
  List<ChatEntity> findByParticipantId(UUID userId);

}
