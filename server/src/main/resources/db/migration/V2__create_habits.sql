CREATE TABLE habits (
    id            UUID PRIMARY KEY,
    -- Deleting a user deletes their habits too.
    user_id       UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name          VARCHAR(50) NOT NULL,
    emoji         VARCHAR(16) NOT NULL,
    -- Index into the design's 6 habit colors.
    color         SMALLINT    NOT NULL CHECK (color BETWEEN 0 AND 5),
    -- The user's local time of day. NULL means no reminder.
    reminder_time TIME,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Almost every query is "this user's habits", in creation order.
CREATE INDEX habits_user_id_created_at_idx ON habits (user_id, created_at);
