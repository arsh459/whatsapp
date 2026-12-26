package com.arsh459.whatsapp.conversation;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface ReceiptRepository extends Repository<Receipt, Receipt.Key> {

    interface UnreadCount {

        UUID getConversationId();

        long getUnread();
    }

    List<Receipt> findByConversationIdIn(Collection<UUID> conversationIds);

    @Query(nativeQuery = true, value = """
            select m.conversation_id as "conversationId", count(*) as "unread"
            from messages m
            join conversation_users cu on cu.conversation_id = m.conversation_id and cu.user_id = :userId
            left join conversation_receipts r on r.conversation_id = m.conversation_id and r.user_id = :userId
            where m.sender_id <> :userId
              and m.deleted_at is null
              and (r.read_at is null or m.created_at > r.read_at)
            group by m.conversation_id
            """)
    List<UnreadCount> countUnread(UUID userId);

    @Modifying(flushAutomatically = true)
    @Query(nativeQuery = true, value = """
            insert into conversation_receipts (conversation_id, user_id, delivered_at)
            values (:conversationId, :userId, :at)
            on conflict (conversation_id, user_id)
            do update set delivered_at = greatest(conversation_receipts.delivered_at, excluded.delivered_at)
            """)
    void markDelivered(UUID conversationId, UUID userId, Instant at);

    @Modifying(flushAutomatically = true)
    @Query(nativeQuery = true, value = """
            insert into conversation_receipts (conversation_id, user_id, delivered_at, read_at)
            values (:conversationId, :userId, :at, :at)
            on conflict (conversation_id, user_id)
            do update set delivered_at = greatest(conversation_receipts.delivered_at, excluded.delivered_at),
                          read_at = greatest(conversation_receipts.read_at, excluded.read_at)
            """)
    void markRead(UUID conversationId, UUID userId, Instant at);

    @Modifying(flushAutomatically = true)
    @Query("delete from Receipt r where r.conversationId = :conversationId and r.userId = :userId")
    void remove(UUID conversationId, UUID userId);

    @Query(nativeQuery = true, value = """
            select distinct m.conversation_id
            from messages m
            join conversation_users cu on cu.conversation_id = m.conversation_id and cu.user_id = :userId
            left join conversation_receipts r on r.conversation_id = m.conversation_id and r.user_id = :userId
            where m.sender_id <> :userId
              and (r.delivered_at is null or m.created_at > r.delivered_at)
            """)
    List<UUID> findUndeliveredConversationIds(UUID userId);
}
