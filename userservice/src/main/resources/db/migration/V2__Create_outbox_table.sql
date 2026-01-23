-- Create outbox table for transactional event publishing
CREATE TABLE outbox (
    id UUID PRIMARY KEY,
    event_type VARCHAR(100) NOT NULL,
    event_payload TEXT NOT NULL,
    aggregate_id UUID NOT NULL,
    aggregate_type VARCHAR(50) NOT NULL,
    aggregate_version BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    retry_count INT NOT NULL DEFAULT 0,
    max_retries INT NOT NULL DEFAULT 5,
    next_retry_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP NULL,
    error_message TEXT NULL
);

-- Create indexes for outbox performance and retry logic
CREATE INDEX idx_outbox_status ON outbox(status);
CREATE INDEX idx_outbox_aggregate_id ON outbox(aggregate_id);
CREATE INDEX idx_outbox_event_type ON outbox(event_type);
CREATE INDEX idx_outbox_created_at ON outbox(created_at);
CREATE INDEX idx_outbox_next_retry_at ON outbox(next_retry_at);
CREATE INDEX idx_outbox_retry_count ON outbox(retry_count);

-- Create composite index for pending events query optimization
CREATE INDEX idx_outbox_pending_retry ON outbox(status, next_retry_at, retry_count);

-- Add check constraints
ALTER TABLE outbox ADD CONSTRAINT chk_outbox_status 
    CHECK (status IN ('PENDING', 'PROCESSED', 'FAILED'));

ALTER TABLE outbox ADD CONSTRAINT chk_outbox_retry_count 
    CHECK (retry_count >= 0 AND retry_count <= max_retries);

ALTER TABLE outbox ADD CONSTRAINT chk_outbox_max_retries 
    CHECK (max_retries > 0);

-- Add comment for documentation
COMMENT ON TABLE outbox IS 'Transactional outbox table for reliable event publishing with retry logic';
COMMENT ON COLUMN outbox.event_type IS 'Type of event being published (e.g., UserCreated, UserUpdated, UserDeleted)';
COMMENT ON COLUMN outbox.aggregate_id IS 'ID of the aggregate that generated the event';
COMMENT ON COLUMN outbox.aggregate_type IS 'Type of aggregate (e.g., User)';
COMMENT ON COLUMN outbox.aggregate_version IS 'Version of the aggregate when event was generated';
COMMENT ON COLUMN outbox.status IS 'Processing status: PENDING, PROCESSED, or FAILED';
COMMENT ON COLUMN outbox.retry_count IS 'Number of retry attempts made';
COMMENT ON COLUMN outbox.max_retries IS 'Maximum number of retry attempts allowed';
COMMENT ON COLUMN outbox.next_retry_at IS 'Timestamp when next retry should be attempted';
COMMENT ON COLUMN outbox.processed_at IS 'Timestamp when event was successfully processed';
COMMENT ON COLUMN outbox.error_message IS 'Error message from last failed processing attempt';