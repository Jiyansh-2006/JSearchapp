CREATE TABLE inverted_index (
    id BIGINT NOT NULL AUTO_INCREMENT,

    term_id BIGINT NOT NULL,
    document_id BIGINT NOT NULL,

    term_frequency INT NOT NULL DEFAULT 0,

    positions JSON,

    PRIMARY KEY (id),

    CONSTRAINT fk_inverted_index_term
        FOREIGN KEY (term_id)
        REFERENCES terms(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_inverted_index_document
        FOREIGN KEY (document_id)
        REFERENCES documents(id)
        ON DELETE CASCADE,

    CONSTRAINT uq_inverted_index_term_document
        UNIQUE (term_id, document_id),

    INDEX idx_inverted_index_term_document (term_id, document_id)
);