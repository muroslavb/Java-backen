package com.example.demo.importer;

import com.example.demo.config.AuditingConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CatalogImportJobListener implements JobExecutionListener {
    private static final String IMPORTER = "catalog-csv-import";
    private final ImportRecordService records;
    private final ThreadLocal<SecurityContext> previousContext = new ThreadLocal<>();

    @Override
    public void beforeJob(JobExecution jobExecution) {
        previousContext.set(SecurityContextHolder.getContext());
        SecurityContext importContext = SecurityContextHolder.createEmptyContext();
        importContext.setAuthentication(new UsernamePasswordAuthenticationToken(IMPORTER, "n/a",
                List.of(new SimpleGrantedAuthority("ROLE_IMPORT"))));
        SecurityContextHolder.setContext(importContext);
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        try {
            long recordId = jobExecution.getJobParameters().getLong("importRecordId");
            records.finish(recordId, jobExecution.getId(), jobExecution.getStatus().name());
        } finally {
            SecurityContext old = previousContext.get();
            if (old == null) SecurityContextHolder.clearContext();
            else SecurityContextHolder.setContext(old);
            previousContext.remove();
        }
    }
}
