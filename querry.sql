-- Users table, including each user's unique username.
CREATE TABLE users (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL
);

-- Friendships use the two user IDs as their composite primary key.
CREATE TABLE friendships (
    id_user1 INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    id_user2 INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    friends_from TIMESTAMP NOT NULL,
    CONSTRAINT chk_different_users CHECK (id_user1 != id_user2),
    CONSTRAINT pk_friendship PRIMARY KEY (id_user1, id_user2)
);

CREATE TABLE friend_requests (
    id BIGSERIAL PRIMARY KEY,
    from_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    to_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_friend_request_different_users CHECK (from_id <> to_id)
);

CREATE UNIQUE INDEX uq_pending_friend_request_pair
    ON friend_requests (LEAST(from_id, to_id), GREATEST(from_id, to_id))
    WHERE status = 'PENDING';

SELECT * FROM users;
SELECT * FROM friendships;
SELECT * FROM friend_requests;