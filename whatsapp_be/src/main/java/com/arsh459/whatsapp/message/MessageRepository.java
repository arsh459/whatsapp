package com.arsh459.whatsapp.message;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MessageRepository extends JpaRepository<Message, UUID> {

    @EntityGraph(attributePaths = "sender")
    List<Message> findByConversationIdOrderByCreatedAtDescIdDesc(UUID conversationId, Limit limit);

    @EntityGraph(attributePaths = "sender")
    @Query("""
            select m from Message m
            where m.conversation.id = :conversationId
              and (m.createdAt < :createdAt or (m.createdAt = :createdAt and m.id < :id))
            order by m.createdAt desc, m.id desc
            """)
    List<Message> findOlder(UUID conversationId, Instant createdAt, UUID id, Limit limit);

    @Query("""
            select new com.arsh459.whatsapp.message.MessageMatch(m.id, m.createdAt) from Message m
            where m.conversation.id = :conversationId
              and lower(m.text) like lower(:pattern) escape '\\'
            order by m.createdAt desc, m.id desc
            """)
    List<MessageMatch> search(UUID conversationId, String pattern, Limit limit);
}
