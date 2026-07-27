package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {
    private final UserStorage userStorage;

    public User getUserById(int id) {
        log.debug("Получение пользователя по id: {}", id);
        return userStorage.getUserById(id);
    }

    public List<User> getAllUsers() {
        log.debug("Получение всех пользователей");
        return userStorage.getAllUsers();
    }

    public User createUser(User user) {
        log.debug("Создание пользователя: {}", user);
        validateUser(user);
        if (user.getName() == null || user.getName().isBlank()) {
            user.setName(user.getLogin());
            log.debug("Имя установлено как логин: {}", user.getLogin());
        }
        return userStorage.createUser(user);
    }

    public User updateUser(User user) {
        log.debug("Обновление пользователя: {}", user);
        validateUser(user);
        User existingUser = userStorage.getUserById(user.getId());

        existingUser.setEmail(user.getEmail());
        existingUser.setLogin(user.getLogin());
        existingUser.setName(user.getName() != null && !user.getName().isBlank()
                ? user.getName() : user.getLogin());
        existingUser.setBirthday(user.getBirthday());

        return userStorage.updateUser(existingUser);
    }

    public void addFriend(int userId, int friendId) {
        log.debug("Добавление друга {} пользователю {}", friendId, userId);

        if (!userStorage.userExists(userId)) {
            throw new NotFoundException("Пользователь с id " + userId + " не найден");
        }
        if (!userStorage.userExists(friendId)) {
            throw new NotFoundException("Пользователь с id " + friendId + " не найден");
        }

        User user = userStorage.getUserById(userId);
        User friend = userStorage.getUserById(friendId);

        user.getFriends().add(friendId);
        friend.getFriends().add(userId);

        log.info("Пользователь {} и {} стали друзьями", userId, friendId);
    }

    public void removeFriend(int userId, int friendId) {
        log.debug("Удаление друга {} у пользователя {}", friendId, userId);
        User user = userStorage.getUserById(userId);
        User friend = userStorage.getUserById(friendId);

        user.getFriends().remove(friendId);
        friend.getFriends().remove(userId);

        log.info("Пользователь {} и {} перестали быть друзьями", userId, friendId);
    }

    public List<User> getFriends(int userId) {
        log.debug("Получение списка друзей пользователя {}", userId);
        User user = userStorage.getUserById(userId);

        return user.getFriends().stream()
                .map(userStorage::getUserById)
                .collect(Collectors.toList());
    }

    public List<User> getCommonFriends(int userId, int otherId) {
        log.debug("Получение общих друзей пользователей {} и {}", userId, otherId);
        User user = userStorage.getUserById(userId);
        User other = userStorage.getUserById(otherId);

        Set<Integer> commonFriends = new HashSet<>(user.getFriends());
        commonFriends.retainAll(other.getFriends());

        return commonFriends.stream()
                .map(userStorage::getUserById)
                .collect(Collectors.toList());
    }

    private void validateUser(User user) {
        if (user.getEmail() == null || user.getEmail().isBlank() || !user.getEmail().contains("@")) {
            log.error("Некорректная электронная почта: {}", user.getEmail());
            throw new IllegalArgumentException("Электронная почта не может быть пустой и должна содержать @");
        }
        if (user.getLogin() == null || user.getLogin().isBlank() || user.getLogin().contains(" ")) {
            log.error("Некорректный логин: {}", user.getLogin());
            throw new IllegalArgumentException("Логин не может быть пустым и содержать пробелы");
        }
        if (user.getBirthday() != null && user.getBirthday().isAfter(java.time.LocalDate.now())) {
            log.error("Дата рождения в будущем: {}", user.getBirthday());
            throw new IllegalArgumentException("Дата рождения не может быть в будущем");
        }
    }
}