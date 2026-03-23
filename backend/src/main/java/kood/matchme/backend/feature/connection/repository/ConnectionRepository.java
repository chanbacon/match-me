package kood.matchme.backend.feature.connection.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import kood.matchme.backend.feature.connection.model.Connection;

public interface ConnectionRepository extends JpaRepository<Connection, String> {

  @Query("SELECT c FROM Connection c WHERE c.smallerId.id = :smallerId AND c.biggerId.id = :biggerId")
  Optional<Connection> findByParticipantIds(String smallerId, String biggerId);

}
