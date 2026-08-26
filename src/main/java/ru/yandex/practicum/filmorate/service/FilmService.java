package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.GenreDto;
import ru.yandex.practicum.filmorate.dto.MpaDto;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.film.FilmStorage;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class FilmService {
    @Qualifier("filmDbStorage")
    private final FilmStorage filmStorage;
    @Qualifier("userDbStorage")
    private final UserStorage userStorage;
    private final GenreService genreService;
    private final MpaService mpaService;
    private static final int MAX_DESCRIPTION_LENGTH = 200;

    public Film getFilmById(int id) {
        log.info("Получение фильма по id: {}", id);
        return filmStorage.getFilmById(id);
    }

    public List<Film> getAllFilms() {
        log.debug("Получение всех фильмов");
        return filmStorage.getAllFilms();
    }

    public Film createFilm(Film film) {
        validateFilm(film);

        if (film.getMpa() != null) {
            int mpaId = film.getMpa().getId();
            MpaDto existingMpa = mpaService.getMpaById(mpaId);
            if (existingMpa == null) {
                throw new NotFoundException("MPA с id " + mpaId + " не найден");
            }
        }

        if (film.getGenres() != null && !film.getGenres().isEmpty()) {
            Set<Integer> genreIds = film.getGenres().stream()
                    .map(GenreDto::getId)
                    .collect(Collectors.toSet());
            genreService.validateGenresExist(genreIds);
        }

        Film created = filmStorage.createFilm(film);
        log.info("Создан фильм: id={}", created.getId());
        log.debug("film={}", created);
        return created;
    }

    public Film updateFilm(Film film) {
        validateFilm(film);
        Film updated = filmStorage.updateFilm(film);
        log.info("Обновлён фильм: id={}", updated.getId());
        log.debug("film={}", updated);
        return updated;
    }

    public void addLike(int filmId, int userId) {
        Film film = filmStorage.getFilmById(filmId);
        checkUserExists(userId);

        if (!film.getLikes().add(userId)) {
            log.warn("Пользователь {} уже поставил лайк фильму {}", userId, filmId);
            throw new ValidationException("Пользователь уже поставил лайк этому фильму");
        }

        filmStorage.updateFilm(film);
        log.info("Пользователь {} поставил лайк фильму {}", userId, filmId);
    }

    public void removeLike(int filmId, int userId) {
        Film film = filmStorage.getFilmById(filmId);
        checkUserExists(userId);

        film.getLikes().remove(userId);

        filmStorage.updateFilm(film);
        log.info("Пользователь {} удалил лайк фильму {}", userId, filmId);
    }

    public List<Film> getPopularFilms(int count) {
        if (count <= 0) {
            count = 10;
        }
        log.info("Получение {} популярных фильмов", count);
        return filmStorage.getPopularFilms(count);
    }

    private void checkUserExists(int userId) {
        if (!userStorage.userExists(userId)) {
            throw new NotFoundException("Пользователь с id " + userId + " не найден");
        }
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