package ru.yandex.practicum.filmorate.storage.film;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class InMemoryFilmStorage implements FilmStorage {
    private final Map<Integer, Film> films = new HashMap<>();
    private int currentId = 1;

    @Override
    public List<Film> getAllFilms() {
        log.debug("Получение всех фильмов из хранилища");
        return new ArrayList<>(films.values());
    }

    @Override
    public Film getFilmById(int id) {
        log.debug("Получение фильма с id: {}", id);
        Film film = films.get(id);
        if (film == null) {
            throw new NotFoundException("Фильм с id " + id + " не найден");
        }
        return film;
    }

    @Override
    public Film createFilm(Film film) {
        log.debug("Создание фильма в хранилище: {}", film);
        film.setId(currentId++);
        films.put(film.getId(), film);
        return film;
    }

    @Override
    public Film updateFilm(Film film) {
        log.debug("Обновление фильма в хранилище: {}", film);
        if (!films.containsKey(film.getId())) {
            throw new NotFoundException("Фильм с id " + film.getId() + " не найден");
        }
        films.put(film.getId(), film);
        return film;
    }

    @Override
    public boolean deleteFilm(int id) {
        log.debug("Удаление фильма с id: {}", id);
        return films.remove(id) != null;
    }

    @Override
    public boolean filmExists(int id) {
        return films.containsKey(id);
    }

    @Override
    public List<Film> getPopularFilms(int count) {
        log.debug("Получение {} популярных фильмов из хранилища", count);
        return films.values().stream()
                .sorted((f1, f2) -> Integer.compare(f2.getLikes().size(), f1.getLikes().size()))
                .limit(count)
                .toList();
    }
}