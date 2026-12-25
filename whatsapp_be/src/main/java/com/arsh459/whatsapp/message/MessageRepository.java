package com.arsh459.whatsapp.message;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, UUID> {

    Optional<Message> findByIdAndSenderId(UUID id, UUID senderId);

    @EntityGraph(attributePaths = "sender")
    List<Message> findByConversationIdOrderByCreatedAt(UUID conversationId);
}
