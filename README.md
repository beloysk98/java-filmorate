# java-filmorate
Template repository for Filmorate project.
https://dbdiagram.io/d/6a8dc02d6440800f52dea878
Примеры запросов
-- Все фильмы с жанрами и рейтингом
SELECT f.*, m.code AS mpa
FROM films f
LEFT JOIN mpa_ratings m ON m.mpa_id = f.mpa_id;

-- Все пользователи
SELECT * FROM users;

-- Топ N популярных фильмов по числу лайков
SELECT f.film_id, f.name, COUNT(l.user_id) AS likes_count
FROM films f
LEFT JOIN likes l ON l.film_id = f.film_id
GROUP BY f.film_id
ORDER BY likes_count DESC
LIMIT :N;

-- Общие друзья пользователя A и пользователя B
SELECT u.*
FROM friendships fa
JOIN friendships fb ON fa.friend_id = fb.friend_id
JOIN users u ON u.user_id = fa.friend_id
WHERE fa.user_id = :userA
AND fb.user_id = :userB
AND fa.status = 'CONFIRMED'
AND fb.status = 'CONFIRMED';