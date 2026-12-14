-- Tabelul users care include username-ul
CREATE TABLE users (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL
);

-- Tabelul friendships (rămâne cu ID separat, generat de tine în Service)
CREATE TABLE friendships (
    id_user1 INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    id_user2 INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    friends_from TIMESTAMP NOT NULL,
    CONSTRAINT chk_different_users CHECK (id_user1 != id_user2),
    CONSTRAINT pk_friendship PRIMARY KEY (id_user1, id_user2)
);

-- Requests are retained after a response. A rejected request may be resent by
-- resetting its status to PENDING and refreshing its date on the same row.
CREATE TABLE friend_requests (
    from_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    to_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    status VARCHAR(16) NOT NULL CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    date TIMESTAMP NOT NULL,
    CONSTRAINT chk_different_request_users CHECK (from_id != to_id),
    CONSTRAINT pk_friend_request PRIMARY KEY (from_id, to_id)
);

SELECT * FROM users;
SELECT * FROM friendships;
SELECT * FROM friend_requests;