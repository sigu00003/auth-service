CREATE TABLE users (
                       id            UUID PRIMARY KEY,
                       username      VARCHAR(50)  NOT NULL,
                       email         VARCHAR(100) NOT NULL,
                       password_hash VARCHAR(100) NOT NULL,
                       role          VARCHAR(30)  NOT NULL,
                       created_at    TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE UNIQUE INDEX ux_users_username_lower ON users (lower(username));
CREATE UNIQUE INDEX ux_users_email_lower    ON users (lower(email));