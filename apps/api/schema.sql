CREATE TABLE IF NOT EXISTS radio_mar (
    google_subject TEXT PRIMARY KEY NOT NULL,
    completed INTEGER NOT NULL CHECK (completed BETWEEN 0 AND 288)
);

CREATE TABLE IF NOT EXISTS learners (
    google_subject TEXT PRIMARY KEY NOT NULL,
    completed INTEGER NOT NULL CHECK (completed BETWEEN 0 AND 18)
);
