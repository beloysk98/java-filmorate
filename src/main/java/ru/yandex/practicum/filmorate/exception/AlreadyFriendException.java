package ru.yandex.practicum.filmorate.exception;

public class AlreadyFriendException extends RuntimeException {
    public AlreadyFriendException(String message) {
        super(message);
    }
}