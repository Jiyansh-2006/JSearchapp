CREATE TABLE search_queries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    query VARCHAR(500) NOT NULL,
    search_count BIGINT NOT NULL DEFAULT 1,
    last_searched_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),

    UNIQUE KEY uq_search_queries_query (query),

    INDEX idx_search_queries_query (query),

    INDEX idx_search_queries_count (
        search_count DESC
    )
);