-- Each user's time zone (IANA id like "Asia/Amman"), kept up to date from the app's X-Time-Zone header.
-- Needed for groups: "did Sara check in today?" must use Sara's today, not the viewer's.
ALTER TABLE users ADD COLUMN time_zone VARCHAR(64) NOT NULL DEFAULT 'UTC';

-- A habit can be shared with one group.
-- ON DELETE SET NULL: if the group is deleted, the habit stays; it just isn't shared anymore.
ALTER TABLE habits ADD COLUMN group_id UUID REFERENCES groups (id) ON DELETE SET NULL;

-- At most ONE habit per person per group. "Partial" index: the rule only applies to rows WHERE group_id
-- is set, so any number of habits can be "Just me" (group_id NULL).
CREATE UNIQUE INDEX habits_one_per_user_per_group ON habits (user_id, group_id) WHERE group_id IS NOT NULL;
