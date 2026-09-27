CREATE TABLE users (
    id            UUID PRIMARY KEY,
    name          VARCHAR(50)  NOT NULL,
    -- Always stored trimmed and lowercase (UserRules.normalizeEmail), so a plain UNIQUE is enough.
    email         VARCHAR(254) NOT NULL UNIQUE,
    password_hash TEXT         NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
