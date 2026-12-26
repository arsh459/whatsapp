ALTER TABLE users ADD COLUMN last_seen_at TIMESTAMPTZ;

ALTER TABLE conversation_users DROP CONSTRAINT conversation_users_pkey;
ALTER TABLE conversation_users DROP CONSTRAINT conversation_users_conversation_id_user_id_key;
ALTER TABLE conversation_users DROP COLUMN position;
ALTER TABLE conversation_users ADD PRIMARY KEY (conversation_id, user_id);

CREATE TABLE conversation_receipts (
    conversation_id UUID NOT NULL REFERENCES conversations (id) ON DELETE CASCADE,
    user_id         UUID NOT NULL REFERENCES users (id),
    delivered_at    TIMESTAMPTZ,
    read_at         TIMESTAMPTZ,
    PRIMARY KEY (conversation_id, user_id)
);

INSERT INTO conversation_receipts (conversation_id, user_id, delivered_at, read_at)
SELECT conversation_id, user_id, now(), now() FROM conversation_users;

ALTER TABLE messages
    ADD COLUMN reply_to_id UUID REFERENCES messages (id) ON DELETE SET NULL,
    ADD COLUMN edited_at   TIMESTAMPTZ,
    ADD COLUMN deleted_at  TIMESTAMPTZ;

CREATE INDEX idx_messages_reply_to ON messages (reply_to_id);

CREATE TABLE message_reactions (
    message_id UUID        NOT NULL REFERENCES messages (id) ON DELETE CASCADE,
    user_id    UUID        NOT NULL REFERENCES users (id),
    emoji      VARCHAR(32) NOT NULL,
    PRIMARY KEY (message_id, user_id)
);
