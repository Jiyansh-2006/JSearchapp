CREATE TABLE terms (
    id BIGINT NOT NULL AUTO_INCREMENT,
    term VARCHAR(255) NOT NULL,
    document_frequency BIGINT NOT NULL DEFAULT 0,

    PRIMARY KEY (id),

    CONSTRAINT uq_terms_term
        UNIQUE (term)
);