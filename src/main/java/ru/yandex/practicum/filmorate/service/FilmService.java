package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.film.FilmStorage;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class FilmService {
    private final FilmStorage filmStorage;
    private final UserStorage userStorage;
    private static final int MAX_DESCRIPTION_LENGTH = 200;

    public Film getFilmById(int id) {
        log.debug("Получение фильма по id: {}", id);
        return filmStorage.getFilmById(id);
    }

    public List<Film> getAllFilms() {
        log.debug("Получение всех фильмов");
        return filmStorage.getAllFilms();
    }

    public Film createFilm(Film film) {
        log.debug("Создание фильма: {}", film);
        validateFilm(film);
        return filmStorage.createFilm(film);
    }

    public Film updateFilm(Film film) {
        log.debug("Обновление фильма: {}", film);
        validateFilm(film);
        return filmStorage.updateFilm(film);
    }

    public void addLike(int filmId, int userId) {
        log.debug("Добавление лайка фильму {} от пользователя {}", filmId, userId);

        Film film = filmStorage.getFilmById(filmId);

        if (!userStorage.userExists(userId)) {
            throw new NotFoundException("Пользователь с id " + userId + " не найден");
        }

        if (!film.getLikes().add(userId)) {
            log.warn("Пользователь {} уже поставил лайк фильму {}", userId, filmId);
            throw new IllegalArgumentException("Пользователь уже поставил лайк этому фильму");
        }

        log.info("Пользователь {} поставил лайк фильму {}", userId, filmId);
    }

    public void removeLike(int filmId, int userId) {
        log.debug("Удаление лайка фильму {} от пользователя {}", filmId, userId);

        Film film = filmStorage.getFilmById(filmId);

        if (!userStorage.userExists(userId)) {
            throw new NotFoundException("Пользователь с id " + userId + " не найден");
        }

        if (!film.getLikes().remove(userId)) {
            log.warn("Пользователь {} не ставил лайк фильму {}", userId, filmId);
            throw new IllegalArgumentException("Пользователь не ставил лайк этому фильму");
        }

        log.info("Пользователь {} удалил лайк фильму {}", userId, filmId);
    }

    public List<Film> getPopularFilms(int count) {
        log.debug("Получение {} популярных фильмов", count);
        if (count <= 0) {
            count = 10;
        }

        return filmStorage.getAllFilms().stream()
                .sorted((f1, f2) -> Integer.compare(f2.getLikes().size(), f1.getLikes().size()))
                .limit(count)
                .collect(Collectors.toList());
    }

    private void validateFilm(Film film) {
        if (film.getName() == null || film.getName().isBlank()) {
            log.error("Название фильма не может быть пустым");
            throw new IllegalArgumentException("Название фильма не может быть пустым");
        }
        if (film.getDescription() != null && film.getDescription().length() > MAX_DESCRIPTION_LENGTH) {
            log.error("Описание фильма превышает {} символов", MAX_DESCRIPTION_LENGTH);
            throw new IllegalArgumentException("Описание фильма не может превышать " + MAX_DESCRIPTION_LENGTH + " символов");
        }
        if (film.getReleaseDate() != null &&
                film.getReleaseDate().isBefore(LocalDate.of(1895, 12, 28))) {
            log.error("Дата релиза ранее 28 декабря 1895 года");
            throw new IllegalArgumentException("Дата релиза не может быть раньше 28 декабря 1895 года");
        }
        if (film.getDuration() <= 0) {
            log.error("Продолжительность фильма должна быть положительной");
            throw new IllegalArgumentException("Продолжительность фильма должна быть положительным числом");
        }
    }
}