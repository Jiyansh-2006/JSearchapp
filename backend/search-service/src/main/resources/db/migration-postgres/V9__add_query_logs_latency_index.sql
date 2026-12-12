CREATE INDEX idx_query_logs_created_at_latency
ON query_logs (created_at, latency_ms);