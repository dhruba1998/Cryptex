CREATE SCHEMA fixtures;
CREATE TABLE fixtures.accounts (
    id integer PRIMARY KEY,
    email text NOT NULL UNIQUE
);

INSERT INTO fixtures.accounts (id, email)
VALUES (1, 'alice@example.invalid'), (2, 'bob@example.invalid');
