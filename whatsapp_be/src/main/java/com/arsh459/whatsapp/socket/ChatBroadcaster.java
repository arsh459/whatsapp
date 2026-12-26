package com.arsh459.whatsapp.socket;

import com.arsh459.whatsapp.conversation.ConversationEvent;
import com.arsh459.whatsapp.message.MessageUpdated;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ChatBroadcaster {

    private final ChatBus chatBus;

    public ChatBroadcaster(ChatBus chatBus) {
        this.chatBus = chatBus;
    }

    @TransactionalEventListener
    public void onConversationChanged(ConversationEvent.Changed event) {
        send(event.recipients(), "conversation changed", event.conversationId());
    }

    @TransactionalEventListener
    public void onReceiptUpdated(ConversationEvent.ReceiptUpdated event) {
        send(event.recipients(), "receipt", event.receipt());
    }

    @TransactionalEventListener
    public void onMessageUpdated(MessageUpdated event) {
        send(event.recipients(), "message updated", event.message());
    }

    private void send(List<UUID> recipients, String name, Object payload) {
        recipients.forEach(userId -> chatBus.send(ChatSocketHandler.userRoom(userId.toString()), name, payload));
    }
}
