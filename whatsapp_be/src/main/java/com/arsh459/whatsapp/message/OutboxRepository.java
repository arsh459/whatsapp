package com.arsh459.whatsapp.message;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OutboxRepository extends JpaRepository<OutboxEntry, Long> {

    @Query(nativeQuery = true, value = """
            select * from message_outbox
            order by id
            limit :limit
            for update skip locked
            """)
    List<OutboxEntry> lockNext(int limit);
}
