package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.dto.MpaDto;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.MPA;
import ru.yandex.practicum.filmorate.storage.mpa.MpaStorage;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MpaService {
    private final MpaStorage mpaStorage;

    public List<MpaDto> getAllMpa() {
        return mpaStorage.getAllMpa().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public MpaDto getMpaById(int id) {
        MPA mpa = mpaStorage.getMpaById(id)
                .orElseThrow(() -> new NotFoundException("Рейтинг MPA с id " + id + " не найден"));
        return toDto(mpa);
    }

    private MpaDto toDto(MPA mpa) {
        return new MpaDto(mpa.ordinal() + 1, mpa.getCode());
    }
}