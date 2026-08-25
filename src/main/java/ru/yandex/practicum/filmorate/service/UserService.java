package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.model.Friend;
import ru.yandex.practicum.filmorate.model.FriendshipStatus;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {
    @Qualifier("userDbStorage")
    private final UserStorage userStorage;

    public User getUserById(int id) {
        log.info("Получение пользователя по id: {}", id);
        return userStorage.getUserById(id);
    }

    public List<User> getAllUsers() {
        log.debug("Получение всех пользователей");
        return userStorage.getAllUsers();
    }

    public User createUser(User user) {
        validateUser(user);
        if (user.getName() == null || user.getName().isBlank()) {
            user.setName(user.getLogin());
        }
        User created = userStorage.createUser(user);
        log.info("Создан пользователь: id={}", created.getId());
        log.debug("user={}", created);
        return created;
    }

    public User updateUser(User user) {
        validateUser(user);
        User existingUser = userStorage.getUserById(user.getId());

        existingUser.setEmail(user.getEmail());
        existingUser.setLogin(user.getLogin());
        existingUser.setName(user.getName() != null && !user.getName().isBlank()
                ? user.getName() : user.getLogin());
        existingUser.setBirthday(user.getBirthday());

        User updated = userStorage.updateUser(existingUser);
        log.info("Обновлён пользователь: id={}", updated.getId());
        log.debug("user={}", updated);
        return updated;
    }

    public void addFriend(int userId, int friendId) {
        User user = userStorage.getUserById(userId);
        userStorage.getUserById(friendId);

        boolean alreadyFriend = user.getFriends().stream()
                .anyMatch(f -> f.getUserId() == friendId);

        if (alreadyFriend) {
            log.warn("Пользователь {} уже в друзьях у {}", friendId, userId);
            throw new IllegalArgumentException("Этот пользователь уже в друзьях");
        }

        user.getFriends().add(new Friend(friendId, FriendshipStatus.CONFIRMED));

        userStorage.updateUser(user);
        log.info("Пользователь {} добавил в друзья {}", userId, friendId);
    }

    public void removeFriend(int userId, int friendId) {
        log.debug("Удаление друга {} у пользователя {}", friendId, userId);
        User user = userStorage.getUserById(userId);
        userStorage.getUserById(friendId);

        user.getFriends().removeIf(f -> f.getUserId() == friendId);

        userStorage.updateUser(user);
        log.info("Пользователь {} удалил из друзей {}", userId, friendId);
    }

    public List<User> getFriends(int userId) {
        log.debug("Получение списка друзей пользователя {}", userId);
        User user = userStorage.getUserById(userId);
        Set<Integer> confirmedFriendIds = user.getFriends().stream()
                .filter(f -> f.getStatus() == FriendshipStatus.CONFIRMED)
                .map(Friend::getUserId)
                .collect(Collectors.toSet());
        return userStorage.getUsersByIds(confirmedFriendIds);
    }

    public List<User> getCommonFriends(int userId, int otherId) {
        log.debug("Получение общих друзей пользователей {} и {}", userId, otherId);
        return userStorage.getCommonFriends(userId, otherId);
    }

    private void upsertFriend(User user, int friendId, FriendshipStatus status) {
        user.getFriends().removeIf(f -> f.getUserId() == friendId);
        user.getFriends().add(new Friend(friendId, status));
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
        if (user.getBirthday() != null && user.getBirthday().isAfter(LocalDate.now())) {
            log.error("Дата рождения в будущем: {}", user.getBirthday());
            throw new IllegalArgumentException("Дата рождения не может быть в будущем");
        }
    }
}