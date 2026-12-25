package com.arsh459.whatsapp.conversation;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {

    boolean existsByIdAndUsersId(UUID conversationId, UUID userId);

    @Query("""
            select c from Conversation c
            join c.users first
            join c.users second
            where c.group = false
              and first.id = :firstUserId
              and second.id = :secondUserId
            order by c.createdAt
            """)
    List<Conversation> findDirectConversations(UUID firstUserId, UUID secondUserId);

    @Query("""
            select c from Conversation c
            join c.users member
            where member.id = :userId
            order by c.updatedAt desc
            """)
    List<Conversation> findAllByMember(UUID userId);
}
