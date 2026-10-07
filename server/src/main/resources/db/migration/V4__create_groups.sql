CREATE TABLE groups (
    id          UUID PRIMARY KEY,
    name        VARCHAR(40) NOT NULL,
    -- 7 letters from GroupRules.CODE_ALPHABET, stored without the dash. UNIQUE: no two groups share a code.
    invite_code VARCHAR(7)  NOT NULL UNIQUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Many-to-many: a user can be in many groups, a group has many users.
CREATE TABLE group_members (
    group_id  UUID        NOT NULL REFERENCES groups (id) ON DELETE CASCADE,
    user_id   UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    joined_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    -- The same person can't be in the same group twice.
    PRIMARY KEY (group_id, user_id)
);

-- The primary key already finds "members of a group" fast (group_id comes first).
-- "Groups of a user" needs its own index.
CREATE INDEX group_members_user_id_idx ON group_members (user_id);
