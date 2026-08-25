-- Таблица пользователей
CREATE TABLE IF NOT EXISTS users
(
    user_id
    INT
    PRIMARY
    KEY
    AUTO_INCREMENT,
    email
    VARCHAR
(
    255
) NOT NULL,
    login VARCHAR
(
    255
) NOT NULL,
    name VARCHAR
(
    255
),
    birthday DATE
    );

-- Таблица дружбы (односторонняя)
CREATE TABLE IF NOT EXISTS friendships
(
    user_id
    INT
    NOT
    NULL,
    friend_id
    INT
    NOT
    NULL,
    status
    VARCHAR
(
    20
) NOT NULL,
    PRIMARY KEY
(
    user_id,
    friend_id
),
    FOREIGN KEY
(
    user_id
) REFERENCES users
(
    user_id
) ON DELETE CASCADE,
    FOREIGN KEY
(
    friend_id
) REFERENCES users
(
    user_id
)
  ON DELETE CASCADE
    );

-- Таблица рейтингов MPA
CREATE TABLE IF NOT EXISTS mpa_ratings
(
    mpa_id
    INT
    PRIMARY
    KEY
    AUTO_INCREMENT,
    name
    VARCHAR
(
    10
) NOT NULL UNIQUE,
    description VARCHAR
(
    255
)
    );

-- Таблица фильмов
CREATE TABLE IF NOT EXISTS films
(
    film_id
    INT
    PRIMARY
    KEY
    AUTO_INCREMENT,
    name
    VARCHAR
(
    255
) NOT NULL,
    description VARCHAR
(
    200
),
    release_date DATE,
    duration INT,
    mpa_id INT,
    FOREIGN KEY
(
    mpa_id
) REFERENCES mpa_ratings
(
    mpa_id
) ON DELETE SET NULL
    );

-- Таблица жанров
CREATE TABLE IF NOT EXISTS genres
(
    genre_id
    INT
    PRIMARY
    KEY
    AUTO_INCREMENT,
    name
    VARCHAR
(
    50
) NOT NULL UNIQUE
    );

-- Связующая таблица для фильмов и жанров (многие ко многим)
CREATE TABLE IF NOT EXISTS film_genres
(
    film_id
    INT
    NOT
    NULL,
    genre_id
    INT
    NOT
    NULL,
    PRIMARY
    KEY
(
    film_id,
    genre_id
),
    FOREIGN KEY
(
    film_id
) REFERENCES films
(
    film_id
) ON DELETE CASCADE,
    FOREIGN KEY
(
    genre_id
) REFERENCES genres
(
    genre_id
)
  ON DELETE CASCADE
    );

-- Таблица лайков
CREATE TABLE IF NOT EXISTS likes
(
    film_id
    INT
    NOT
    NULL,
    user_id
    INT
    NOT
    NULL,
    PRIMARY
    KEY
(
    film_id,
    user_id
),
    FOREIGN KEY
(
    film_id
) REFERENCES films
(
    film_id
) ON DELETE CASCADE,
    FOREIGN KEY
(
    user_id
) REFERENCES users
(
    user_id
)
  ON DELETE CASCADE
    );