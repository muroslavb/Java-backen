package com.example.demo.importer;

import com.example.demo.entity.Game;
import com.example.demo.entity.Modification;
import com.example.demo.repository.GameRepository;
import com.example.demo.repository.ModificationRepository;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.regex.Pattern;

@Component
public class CsvModificationProcessor implements ItemProcessor<CsvModificationRow, PreparedModificationRow> {
    private static final Pattern VERSION = Pattern.compile("^v?\\d+\\.\\d+(\\.\\d+)?$");
    private final GameRepository games;
    private final ModificationRepository modifications;

    public CsvModificationProcessor(GameRepository games, ModificationRepository modifications) {
        this.games = games;
        this.modifications = modifications;
    }

    @Override
    public PreparedModificationRow process(CsvModificationRow row) {
        if (row.getGameId() == null || row.getGameId() <= 0) throw invalid(row, "gameId must be a positive number");
        if (row.getName() == null || row.getName().isBlank()) throw invalid(row, "name is required");
        String version = row.getVersion() == null ? "" : row.getVersion().trim();
        if (!version.isEmpty() && !VERSION.matcher(version).matches()) throw invalid(row, "version must match 1.0 or 1.0.0");

        Game game = games.findById(row.getGameId())
                .orElseThrow(() -> invalid(row, "gameId " + row.getGameId() + " does not exist"));
        String name = row.getName().trim();
        String description = row.getDescription();
        String author = row.getAuthorUsername() == null || row.getAuthorUsername().isBlank()
                ? "catalog-csv-import" : row.getAuthorUsername().trim();

        Modification modification = modifications.findFirstByGame_IdAndNameIgnoreCase(game.getId(), name)
                .orElseGet(() -> {
                    Modification created = new Modification();
                    created.setGame(game);
                    created.setName(name);
                    created.setDescription(description);
                    created.setVersion(version);
                    created.setAuthorUsername(author);
                    return created;
                });

        boolean isNew = modification.getId() == null;
        boolean changed = isNew
                || !Objects.equals(modification.getName(), name)
                || !Objects.equals(modification.getDescription(), description)
                || !Objects.equals(modification.getVersion(), version)
                || !Objects.equals(modification.getAuthorUsername(), author);
        if (!changed) return null;

        modification.setGame(game);
        modification.setName(name);
        modification.setDescription(description);
        modification.setVersion(version);
        modification.setAuthorUsername(author);
        return new PreparedModificationRow(row.getLineNumber(), modification);
    }

    private static ImportRowValidationException invalid(CsvModificationRow row, String reason) {
        return new ImportRowValidationException("line " + row.getLineNumber() + ": " + reason);
    }
}
