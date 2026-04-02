package kood.matchme.backend.infrastructure.mapper.helper;

import java.util.Optional;

import org.mapstruct.TargetType;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.adapter.persistence.entity.*;

@Component
@RequiredArgsConstructor
public class EntityReferenceMapper {

  @PersistenceContext
  private final EntityManager entityManager;

  public <E extends JpaEntity, D> E resolve(Id<D> id, @TargetType Class<E> type) {
    if (id == null || id.id() == null)
      return null;
    return entityManager.getReference(type, id.id());
  }

  public <E extends JpaEntity, D> E resolve(Optional<Id<D>> id, @TargetType Class<E> type) {
    if (id == null || id.map(Id::id).isEmpty())
      return null;
    return entityManager.getReference(type, id.get().id());
  }

}
