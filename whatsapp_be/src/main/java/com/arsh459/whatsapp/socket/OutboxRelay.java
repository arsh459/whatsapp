package com.arsh459.whatsapp.socket;

import com.arsh459.whatsapp.message.MessageSent;
import com.arsh459.whatsapp.message.OutboxEntry;
import com.arsh459.whatsapp.message.OutboxRepository;
import jakarta.annotation.PreDestroy;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionOperations;

@Component
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);
    private static final int BATCH_SIZE = 100;

    private final OutboxRepository outbox;
    private final DeliveryQueue deliveryQueue;
    private final TransactionOperations transactions;
    private final AtomicBoolean requested = new AtomicBoolean();
    private final ExecutorService worker = Executors.newSingleThreadExecutor(
            Thread.ofPlatform().daemon().name("outbox-relay").factory());

    public OutboxRelay(OutboxRepository outbox, DeliveryQueue deliveryQueue, TransactionOperations transactions) {
        this.outbox = outbox;
        this.deliveryQueue = deliveryQueue;
        this.transactions = transactions;
    }

    @TransactionalEventListener(MessageSent.class)
    @Scheduled(fixedDelay = 2, timeUnit = TimeUnit.SECONDS)
    public void requestRelay() {
        if (requested.compareAndSet(false, true)) {
            worker.execute(this::relayAll);
        }
    }

    @PreDestroy
    void stop() {
        worker.shutdown();
    }

    private void relayAll() {
        requested.set(false);
        try {
            while (relayBatch() == BATCH_SIZE) {
                log.debug("Relayed a full batch, checking for more");
            }
        } catch (RuntimeException exception) {
            log.warn("Could not relay messages to the queue, will retry: {}", exception.getMessage());
        }
    }

    private int relayBatch() {
        return transactions.execute(status -> {
            List<OutboxEntry> entries = outbox.lockNext(BATCH_SIZE);
            entries.forEach(entry -> deliveryQueue.enqueue(entry.getMessageId()));
            outbox.deleteAllInBatch(entries);
            return entries.size();
        });
    }
}
