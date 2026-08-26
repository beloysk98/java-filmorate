package ru.yandex.practicum.filmorate.storage.user;

import ru.yandex.practicum.filmorate.model.User;

import java.util.List;
import java.util.Set;

public interface UserStorage {
    List<User> getAllUsers();

    User getUserById(int id);

    User createUser(User user);

    User updateUser(User user);

    boolean userExists(int id);

    List<User> getUsersByIds(Set<Integer> ids);

    List<User> getCommonFriends(int userId, int otherId);

    List<User> getFriends(int userId);
}