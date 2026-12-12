CREATE TABLE api_keys (
    id BIGINT NOT NULL AUTO_INCREMENT,

    key_hash CHAR(64) NOT NULL,
    user_id BIGINT NOT NULL,

    rate_limit INT NOT NULL DEFAULT 100,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    revoked_at DATETIME(6),

    PRIMARY KEY (id),

    CONSTRAINT uq_api_keys_key_hash
        UNIQUE (key_hash),

    CONSTRAINT fk_api_keys_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    INDEX idx_api_keys_user_id (user_id)
);