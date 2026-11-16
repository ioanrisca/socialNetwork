-- Tabelul users care include username-ul
CREATE TABLE users (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL
);

-- Tabelul friendships (rămâne cu ID separat, generat de tine în Service)
CREATE TABLE friendships (
    id INTEGER PRIMARY KEY,
    id_user1 INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    id_user2 INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    friends_from TIMESTAMP NOT NULL,
    CONSTRAINT chk_different_users CHECK (id_user1 != id_user2),
    CONSTRAINT unique_friendship UNIQUE (id_user1, id_user2)
);

select * from users
select * from friendships