-- Add retry tracking columns to outbox table
ALTER TABLE outbox ADD COLUMN retry_count INT NOT NULL DEFAULT 0;
ALTER TABLE outbox ADD COLUMN last_retry_at TIMESTAMP NULL;
ALTER TABLE outbox ADD COLUMN next_retry_at TIMESTAMP NULL;
ALTER TABLE outbox ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'PENDING';

-- Add indexes for retry-related queries
CREATE INDEX idx_outbox_status ON outbox(status);
CREATE INDEX idx_outbox_next_retry_at ON outbox(next_retry_at);
CREATE INDEX idx_outbox_retry_count ON outbox(retry_count);

-- Update existing records to have default status
UPDATE outbox SET status = 'PENDING' WHERE status IS NULL OR status = '';
