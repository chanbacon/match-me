package kood.matchme.backend.infrastructure.adapter.persistence;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import kood.matchme.backend.application.port.out.chat.ChatRepositoryPort;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.adapter.persistence.repository.ChatJpaRepository;
import kood.matchme.backend.infrastructure.mapper.domain.ChatMapper;

@Service
@RequiredArgsConstructor
public class ChatRepositoryAdapter implements ChatRepositoryPort {

  private final ChatJpaRepository repository;
  private final ChatMapper mapper;

  @Override
  @Transactional(readOnly = true)
  public Optional<Chat> findById(Id<Chat> chatId) {
    return repository.findById(chatId.id())
        .map(mapper::toDomain);
  }

  @Override
  @Transactional
  public void save(Chat chat) {
    var entity = mapper.toEntity(chat);
    repository.save(entity);
  }

  @Override
  @Transactional(readOnly = true)
  public List<Chat> findByUserId(Id<User> userId) {
    return repository.findByParticipantId(userId.id()).stream()
        .map(mapper::toDomain)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Chat> findByParticipantIds(List<Id<User>> users) {
    if (users.size() > 2)
      throw new IllegalArgumentException("Group chats not supported yet");
    if (users.size() < 2)
      throw new IllegalArgumentException("Must provide 2 participant ids");

    var firstId = users.get(0);
    var secondId = users.get(1);

    var chats = firstId.toString().compareTo(secondId.toString()) < 0
        ? repository.findByParticipantIds(firstId.id(), secondId.id())
        : repository.findByParticipantIds(secondId.id(), firstId.id());

    return chats.map(mapper::toDomain);
  }

  @Override
  @Transactional
  public void markHasUnread(Id<Chat> chatId, List<Id<User>> list) {
    var chat = repository.findById(chatId.id())
        .orElseThrow(() -> new NotFound("Chat"));

    var uuids = list.stream().map(Id::id).collect(Collectors.toSet());
    chat.setHasUnread(chat.getParticipants().stream().filter(u -> uuids.contains(u.getId())).toList());
    repository.save(chat);
  }

}
