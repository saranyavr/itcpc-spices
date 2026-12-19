-- One row per forgot-password request. Only a hash of the OTP is stored, never the OTP itself.
CREATE TABLE password_reset_otp (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users (user_id),
    otp_hash    VARCHAR(100) NOT NULL,
    channel     VARCHAR(10)  NOT NULL,
    expires_at  TIMESTAMP    NOT NULL,
    attempts    INT          NOT NULL DEFAULT 0,
    used        BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_password_reset_otp_user ON password_reset_otp (user_id, used);
