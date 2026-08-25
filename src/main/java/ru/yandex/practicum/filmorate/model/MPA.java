package ru.yandex.practicum.filmorate.model;

public enum MPA {
    G("G", "Нет возрастных ограничений"),
    PG("PG", "Детям рекомендуется смотреть с родителями"),
    PG_13("PG-13", "Детям до 13 лет просмотр не желателен"),
    R("R", "Лицам до 17 лет только в присутствии взрослого"),
    NC_17("NC-17", "Лицам до 18 лет просмотр запрещён");

    private final String code;
    private final String description;

    MPA(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
