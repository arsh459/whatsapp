CREATE TABLE users (
    id         UUID PRIMARY KEY,
    name       VARCHAR(16)  NOT NULL,
    email      VARCHAR(254) NOT NULL UNIQUE,
    picture    TEXT         NOT NULL,
    status     VARCHAR(64)  NOT NULL,
    password   VARCHAR(72)  NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL,
    updated_at TIMESTAMPTZ  NOT NULL
);

CREATE TABLE conversations (
    id                UUID PRIMARY KEY,
    name              TEXT        NOT NULL,
    picture           TEXT        NOT NULL,
    is_group          BOOLEAN     NOT NULL DEFAULT FALSE,
    latest_message_id UUID,
    admin_id          UUID REFERENCES users (id),
    created_at        TIMESTAMPTZ NOT NULL,
    updated_at        TIMESTAMPTZ NOT NULL
);

CREATE TABLE conversation_users (
    conversation_id UUID    NOT NULL REFERENCES conversations (id) ON DELETE CASCADE,
    user_id         UUID    NOT NULL REFERENCES users (id),
    position        INTEGER NOT NULL,
    PRIMARY KEY (conversation_id, position),
    UNIQUE (conversation_id, user_id)
);

CREATE INDEX idx_conversation_users_user ON conversation_users (user_id);

CREATE TABLE messages (
    id              UUID PRIMARY KEY,
    sender_id       UUID        NOT NULL REFERENCES users (id),
    conversation_id UUID        NOT NULL REFERENCES conversations (id) ON DELETE CASCADE,
    message         TEXT,
    files           JSONB       NOT NULL DEFAULT '[]',
    created_at      TIMESTAMPTZ NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_messages_conversation_created ON messages (conversation_id, created_at);

ALTER TABLE conversations
    ADD CONSTRAINT fk_conversations_latest_message
        FOREIGN KEY (latest_message_id) REFERENCES messages (id) ON DELETE SET NULL;
