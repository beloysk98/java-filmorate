package ru.yandex.practicum.filmorate.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(of = "userId")
public class Friend {
    private int userId;
    private FriendshipStatus status;

    public Friend(int userId, FriendshipStatus status) {
        this.userId = userId;
        this.status = status;
    }
}