CREATE TABLE query_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,

    query_text VARCHAR(1000) NOT NULL,

    user_id BIGINT,

    result_count INT NOT NULL DEFAULT 0,
    latency_ms BIGINT NOT NULL,

    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT fk_query_logs_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE SET NULL,

    INDEX idx_query_logs_created_at (created_at),
    INDEX idx_query_logs_user_id (user_id),
    INDEX idx_query_logs_query_text (query_text(100))
);