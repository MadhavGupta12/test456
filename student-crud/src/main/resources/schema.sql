CREATE TABLE IF NOT EXISTS students (
    id      SERIAL PRIMARY KEY,
    name    VARCHAR(100)  NOT NULL,
    email   VARCHAR(150)  NOT NULL UNIQUE,
    course  VARCHAR(100)  NOT NULL
);

INSERT INTO students (name, email, course) VALUES
    ('Alice Johnson',  'alice@example.com',  'Computer Science'),
    ('Bob Smith',      'bob@example.com',    'Mathematics'),
    ('Carol White',    'carol@example.com',  'Data Science')
ON CONFLICT (email) DO NOTHING;
