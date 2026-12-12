CREATE TABLE click_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,

    query_log_id BIGINT NOT NULL,
    document_id BIGINT NOT NULL,

    position INT NOT NULL,

    clicked_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT fk_click_logs_query
        FOREIGN KEY (query_log_id)
        REFERENCES query_logs(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_click_logs_document
        FOREIGN KEY (document_id)
        REFERENCES documents(id)
        ON DELETE CASCADE,

    INDEX idx_click_logs_query_log_id (query_log_id),
    INDEX idx_click_logs_document_id (document_id),
    INDEX idx_click_logs_clicked_at (clicked_at)
);