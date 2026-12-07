-- Make phase
CREATE TABLE IF NOT EXISTS lecturers (
 id INTEGER PRIMARY KEY,
 name TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS courses (
 code TEXT PRIMARY KEY,
 title TEXT NOT NULL,
 credit INTEGER,
 lecturer_id INTEGER REFERENCES lecturers(id)
);
INSERT OR REPLACE INTO lecturers VALUES (1, 'Dr. Aminah');
INSERT OR REPLACE INTO lecturers VALUES (2, 'Dr. Faizal');
INSERT OR REPLACE INTO courses VALUES ('CSM3123', 'Native Mobile Programming', 3, 1);
INSERT OR REPLACE INTO courses VALUES ('CSM3114', 'Mobile App Development', 3, 2);
INSERT OR REPLACE INTO courses VALUES ('CSF3233', 'Cybersecurity', 3, 1);