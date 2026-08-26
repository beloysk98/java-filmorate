package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.GenreDto;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.Genre;
import ru.yandex.practicum.filmorate.storage.genre.GenreStorage;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GenreService {
    private final GenreStorage genreStorage;

    public List<GenreDto> getAllGenres() {
        return genreStorage.getAllGenres().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public GenreDto getGenreById(int id) {
        Genre genre = genreStorage.getGenreById(id)
                .orElseThrow(() -> new NotFoundException("Жанр с id " + id + " не найден"));
        return toDto(genre);
    }

    public void validateGenresExist(Set<Integer> ids) {
        if (!genreStorage.allGenresExist(ids)) {
            throw new NotFoundException("Один или несколько жанров не найдены");
        }
    }

    private GenreDto toDto(Genre genre) {
        return new GenreDto(genre.ordinal() + 1, genre.getDisplayName());
    }
}