CREATE TABLE IF NOT EXISTS app_user (
    id            UUID         PRIMARY KEY,
    email         VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Only the SHA-256 hash of a refresh token is stored. All tokens of one login share a family_id,
-- so a reused (stolen) token can revoke the whole family.
CREATE TABLE IF NOT EXISTS refresh_token (
    id          UUID         PRIMARY KEY,
    user_id     UUID         NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    token_hash  VARCHAR(64)  NOT NULL UNIQUE,
    family_id   UUID         NOT NULL,
    device_info VARCHAR(255),
    expires_at  TIMESTAMPTZ  NOT NULL,
    revoked_at  TIMESTAMPTZ,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_refresh_token_user   ON refresh_token (user_id);
CREATE INDEX IF NOT EXISTS idx_refresh_token_family ON refresh_token (family_id);
