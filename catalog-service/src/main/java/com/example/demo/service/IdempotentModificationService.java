package com.example.demo.service;

import com.example.common.dto.ModificationDto;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class IdempotentModificationService {
    private static final int CREATED = 201;

    private final JdbcTemplate jdbc;
    private final ModificationService modificationService;

    @Transactional
    public IdempotencyResult create(String username, String key, ModificationDto request) {
        if (key == null || key.isBlank() || key.length() > 200) {
            throw new IllegalArgumentException("Idempotency-Key must contain 1 to 200 characters");
        }

        int inserted = jdbc.update("""
                INSERT INTO idempotency_records (author_username, idempotency_key)
                VALUES (?, ?)
                ON CONFLICT (author_username, idempotency_key) DO NOTHING
                """, username, key);

        if (inserted == 0) return replay(username, key);

        ModificationDto created = modificationService.createMod(request);
        jdbc.update("""
                UPDATE idempotency_records SET response_status = ?, response_mod_id = ?, response_game_id = ?,
                    response_name = ?, response_description = ?, response_version = ?, response_author_username = ?
                WHERE author_username = ? AND idempotency_key = ?
                """, CREATED, created.getId(), created.getGameId(), created.getName(), created.getDescription(),
                created.getVersion(), created.getAuthorUsername(), username, key);
        return new IdempotencyResult(created, CREATED, false);
    }

    private IdempotencyResult replay(String username, String key) {
        return jdbc.queryForObject("""
                        SELECT response_status, response_mod_id, response_game_id, response_name,
                               response_description, response_version, response_author_username
                        FROM idempotency_records
                        WHERE author_username = ? AND idempotency_key = ?
                        """,
                (rs, rowNum) -> {
                    Long modId = (Long) rs.getObject("response_mod_id");
                    Long gameId = (Long) rs.getObject("response_game_id");
                    if (modId == null || gameId == null) throw new IllegalStateException("Idempotency response is not available");
                    ModificationDto dto = new ModificationDto();
                    dto.setId(modId);
                    dto.setGameId(gameId);
                    dto.setName(rs.getString("response_name"));
                    dto.setDescription(rs.getString("response_description"));
                    dto.setVersion(rs.getString("response_version"));
                    dto.setAuthorUsername(rs.getString("response_author_username"));
                    return new IdempotencyResult(dto, rs.getInt("response_status"), true);
                }, username, key);
    }

    public record IdempotencyResult(ModificationDto body, int status, boolean replayed) { }
}
