package kood.matchme.backend.infrastructure.adapter.persistence;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kood.matchme.backend.application.port.out.chat.MessageRepositoryPort;
import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.Message;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.adapter.persistence.entity.MessageEntity;
import kood.matchme.backend.infrastructure.adapter.persistence.repository.MessageJpaRepository;
import kood.matchme.backend.infrastructure.mapper.domain.MessageMapper;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MessageRepositoryAdapter implements MessageRepositoryPort {

  private final MessageJpaRepository repository;
  private final MessageMapper mapper;

  @Override
  @Transactional(readOnly = true)
  public List<Message> findByChatId(Id<Chat> chatId, int page, int size) {
    var pageRequest = PageRequest.of(page, size);
    return repository.findAllByChat_Id(chatId.id(), pageRequest).stream()
        .map(mapper::toDomain)
        .toList();
  }

  @Override
  @Transactional
  public void save(Message message) {
    var entity = mapper.toEntity(message);
    repository.save(entity);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Message> findById(Id<Message> messageId) {
    return repository.findById(messageId.id())
        .map(mapper::toDomain);
  }

  @Override
  @Transactional(readOnly = true)
  public List<Optional<Message>> findAllByIds(List<Id<Message>> ids) {
    var uuids = ids.stream().map(Id::id).toList();
    var foundEntities = repository.findAllById(uuids);

    var foundEntitiesByUuid = foundEntities.stream()
        .collect(Collectors.toMap(MessageEntity::getId, m -> m));

    return ids.stream()
        .map(id -> Optional
            .ofNullable(foundEntitiesByUuid.get(id.id()))
            .map(mapper::toDomain))
        .collect(Collectors.toList());
  }

}
