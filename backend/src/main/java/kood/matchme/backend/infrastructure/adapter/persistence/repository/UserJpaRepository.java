package kood.matchme.backend.infrastructure.adapter.persistence.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import kood.matchme.backend.infrastructure.adapter.persistence.entity.UserEntity;

public interface UserJpaRepository extends JpaRepository<UserEntity, UUID> {
  @Query("SELECT u.id FROM UserEntity u")
  List<UUID> findAllIds();

  @Modifying
  @Transactional
  @Query("""
      UPDATE UserEntity u
      SET u.profilePictureUri = :profilePictureUri
      WHERE u.account.email = :email
      """)
  void setProfilePictureUri(String email, String profilePictureUri);
}
