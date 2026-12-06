CREATE TABLE notification (
    id         BIGSERIAL PRIMARY KEY,
    type       VARCHAR(30)  NOT NULL,
    message    VARCHAR(500) NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_notification_created ON notification (created_at DESC);