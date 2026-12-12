CREATE TABLE documents (
    id BIGINT NOT NULL AUTO_INCREMENT,

    url VARCHAR(2048) NOT NULL,
    url_hash CHAR(64) NOT NULL,

    title VARCHAR(500),
    content LONGTEXT NOT NULL,

    crawled_at DATETIME(6) NOT NULL,
    checksum CHAR(64) NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT uq_documents_url_hash
        UNIQUE (url_hash),

    CONSTRAINT uq_documents_checksum
        UNIQUE (checksum)
);