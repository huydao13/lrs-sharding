CREATE TABLE IF NOT EXISTS statements (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_id    VARCHAR(255) NOT NULL,
    actor_name  VARCHAR(255),
    verb_id     VARCHAR(255) NOT NULL,
    object_id   VARCHAR(255) NOT NULL,
    extensions  JSONB,
    timestamp   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    shard_key   INT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_actor_id    ON statements(actor_id);
CREATE INDEX IF NOT EXISTS idx_timestamp   ON statements(timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_shard_key   ON statements(shard_key);
