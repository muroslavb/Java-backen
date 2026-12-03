package com.example.demo.importer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.listener.SkipListener;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ImportSkipLogger implements SkipListener<CsvModificationRow, PreparedModificationRow> {
    @Override public void onSkipInRead(Throwable error) {
        int line = error instanceof FlatFileParseException parse ? parse.getLineNumber() : -1;
        log.warn("CSV import skipped line {} during read: {}", line, reason(error));
    }
    @Override public void onSkipInProcess(CsvModificationRow row, Throwable error) {
        log.warn("CSV import skipped line {} during processing: {}", row.getLineNumber(), reason(error));
    }
    @Override public void onSkipInWrite(PreparedModificationRow row, Throwable error) {
        log.warn("CSV import skipped line {} during write: {}", row.lineNumber(), reason(error));
    }
    private static String reason(Throwable error) {
        return error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
    }
}
