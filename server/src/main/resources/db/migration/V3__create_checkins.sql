CREATE TABLE checkins (
    -- Deleting a habit deletes its check-ins too.
    habit_id   UUID        NOT NULL REFERENCES habits (id) ON DELETE CASCADE,
    -- The user's LOCAL date, from their time zone at check-in time. Not a moment in time, a day on the calendar.
    date       DATE        NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),

    -- One check-in per habit per day, guaranteed by the database. It also serves as the index for "this habit's days".
    PRIMARY KEY (habit_id, date)
);
