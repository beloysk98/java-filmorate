package ru.yandex.practicum.filmorate.storage.mpa;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.model.MPA;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MpaDbStorage implements MpaStorage {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public List<MPA> getAllMpa() {
        String sql = "SELECT mpa_id, name, description FROM mpa_ratings ORDER BY mpa_id";
        return jdbcTemplate.query(sql, (rs, rowNum) -> mapRowToMpa(rs));
    }

    @Override
    public Optional<MPA> getMpaById(int id) {
        String sql = "SELECT mpa_id, name, description FROM mpa_ratings WHERE mpa_id = ?";
        List<MPA> mpas = jdbcTemplate.query(sql, (rs, rowNum) -> mapRowToMpa(rs), id);
        return mpas.stream().findFirst();
    }


    @Override
    public boolean existsById(int id) {
        String sql = "SELECT COUNT(*) FROM mpa_ratings WHERE mpa_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    private MPA mapRowToMpa(ResultSet rs) throws SQLException {
        int id = rs.getInt("mpa_id");
        for (MPA mpa : MPA.values()) {
            if (mpa.ordinal() + 1 == id) {
                return mpa;
            }
        }
        throw new RuntimeException("Unknown MPA id: " + id);
    }
}