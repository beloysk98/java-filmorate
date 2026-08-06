package ru.yandex.practicum.filmorate.storage.user;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.User;

import java.util.*;

@Component
@Slf4j
public class InMemoryUserStorage implements UserStorage {
    private final Map<Integer, User> users = new HashMap<>();
    private int currentId = 1;

    @Override
    public List<User> getAllUsers() {
        log.debug("Получение всех пользователей из хранилища");
        return new ArrayList<>(users.values());
    }

    @Override
    public User getUserById(int id) {
        log.debug("Получение пользователя с id: {}", id);
        User user = users.get(id);
        if (user == null) {
            throw new NotFoundException("Пользователь с id " + id + " не найден");
        }
        return user;
    }

    @Override
    public User createUser(User user) {
        log.debug("Создание пользователя в хранилище: {}", user);
        user.setId(currentId++);
        users.put(user.getId(), user);
        return user;
    }

    @Override
    public User updateUser(User user) {
        log.debug("Обновление пользователя в хранилище: {}", user);
        if (!users.containsKey(user.getId())) {
            throw new NotFoundException("Пользователь с id " + user.getId() + " не найден");
        }
        users.put(user.getId(), user);
        return user;
    }

    @Override
    public boolean userExists(int id) {
        return users.containsKey(id);
    }

    @Override
    public List<User> getUsersByIds(Set<Integer> ids) {
        log.debug("Получение пользователей по id: {}", ids);
        return ids.stream()
                .map(this::getUserById)
                .toList();
    }

    @Override
    public List<User> getCommonFriends(int userId, int otherId) {
        log.debug("Получение общих друзей пользователей {} и {}", userId, otherId);
        User user = getUserById(userId);
        User other = getUserById(otherId);

        Set<Integer> commonIds = new HashSet<>(user.getFriends());
        commonIds.retainAll(other.getFriends());

        return getUsersByIds(commonIds);
    }
}