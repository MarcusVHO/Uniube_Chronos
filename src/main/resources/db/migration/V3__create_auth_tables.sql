CREATE TABLE auth_session (
    id         UUID        PRIMARY KEY,
    user_id    BIGINT      NOT NULL REFERENCES users (id),
    token_hash VARCHAR(64) NOT NULL,
    created_at TIMESTAMP   NOT NULL,
    expires_at TIMESTAMP   NOT NULL,
    revoked_at TIMESTAMP
);

CREATE INDEX idx_auth_session_user ON auth_session (user_id);

-- Sem FK para users: RAs inexistentes também são contados
CREATE TABLE login_attempt (
    ra           VARCHAR(20) PRIMARY KEY,
    failed_count INTEGER     NOT NULL,
    locked_until TIMESTAMP
);
