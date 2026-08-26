package ru.yandex.practicum.filmorate.storage.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@JdbcTest
@AutoConfigureTestDatabase
@ContextConfiguration(classes = UserDbStorage.class)
@Sql(scripts = {"/schema.sql", "/data.sql"})
class UserDbStorageTest {

    @Autowired
    private UserDbStorage userStorage;

    @Test
    void testCreateAndGetUser() {
        User user = new User();
        user.setEmail("test@mail.ru");
        user.setLogin("testLogin");
        user.setName("Test Name");
        user.setBirthday(LocalDate.of(1990, 1, 1));

        User created = userStorage.createUser(user);
        assertThat(created.getId()).isPositive();

        User found = userStorage.getUserById(created.getId());
        assertThat(found)
                .usingRecursiveComparison()
                .ignoringFields("friends")
                .isEqualTo(created);
    }

    @Test
    void testGetAllUsers() {
        User user = new User();
        user.setEmail("test2@mail.ru");
        user.setLogin("testLogin2");
        user.setName("Test Name 2");
        user.setBirthday(LocalDate.of(1990, 1, 1));
        userStorage.createUser(user);

        List<User> users = userStorage.getAllUsers();
        assertThat(users).isNotEmpty();
    }

    @Test
    void testUpdateUser() {
        User user = new User();
        user.setEmail("test3@mail.ru");
        user.setLogin("testLogin3");
        user.setName("Test Name 3");
        user.setBirthday(LocalDate.of(1990, 1, 1));
        User created = userStorage.createUser(user);

        created.setName("Updated Name");
        created.setEmail("updated@mail.ru");
        User updated = userStorage.updateUser(created);

        assertThat(updated.getName()).isEqualTo("Updated Name");
        assertThat(updated.getEmail()).isEqualTo("updated@mail.ru");
    }

    @Test
    void testGetUserByIdNotFound() {
        assertThrows(RuntimeException.class, () -> {
            userStorage.getUserById(9999);
        });
    }
}