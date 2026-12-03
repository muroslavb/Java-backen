package com.example.demo.importer;

import com.example.demo.repository.ModificationRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.LineMapper;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class CatalogImportBatchConfig {
    @Bean("catalogImportExecutor")
    ThreadPoolTaskExecutor catalogImportExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(10);
        executor.setThreadNamePrefix("catalog-import-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        return executor;
    }

    @Bean
    JobLauncher catalogImportJobLauncher(JobRepository repository,
            @Qualifier("catalogImportExecutor") TaskExecutor executor) throws Exception {
        TaskExecutorJobLauncher launcher = new TaskExecutorJobLauncher();
        launcher.setJobRepository(repository);
        launcher.setTaskExecutor(executor);
        launcher.afterPropertiesSet();
        return launcher;
    }

    @Bean
    @StepScope
    FlatFileItemReader<CsvModificationRow> catalogCsvReader(
            @Value("#{jobParameters['filePath']}") String filePath) {
        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setNames("gameId", "name", "description", "version", "authorUsername");
        tokenizer.setDelimiter(",");
        LineMapper<CsvModificationRow> mapper = (line, lineNumber) -> {
            FieldSet fields = tokenizer.tokenize(line);
            CsvModificationRow row = new CsvModificationRow();
            row.setLineNumber(lineNumber);
            row.setGameId(fields.readLong("gameId"));
            row.setName(fields.readString("name"));
            row.setDescription(fields.readString("description"));
            row.setVersion(fields.readString("version"));
            row.setAuthorUsername(fields.readString("authorUsername"));
            return row;
        };
        return new FlatFileItemReaderBuilder<CsvModificationRow>()
                .name("catalogCsvReader")
                .resource(new FileSystemResource(filePath))
                .encoding("UTF-8")
                .linesToSkip(1)
                .lineMapper(mapper)
                .strict(true)
                .build();
    }

    @Bean
    Step catalogModificationImportStep(JobRepository repository,
            PlatformTransactionManager transactionManager,
            FlatFileItemReader<CsvModificationRow> catalogCsvReader,
            CsvModificationProcessor processor,
            ModificationRepository modifications,
            ImportSkipLogger skipLogger,
            @Value("${app.import.chunk-size:100}") int chunkSize,
            @Value("${app.import.skip-limit:25}") int skipLimit) {
        return new StepBuilder("catalogModificationImportStep", repository)
                .<CsvModificationRow, PreparedModificationRow>chunk(chunkSize)
                .transactionManager(transactionManager)
                .reader(catalogCsvReader)
                .processor(processor)
                .writer(chunk -> modifications.saveAll(chunk.getItems().stream()
                        .map(PreparedModificationRow::modification).toList()))
                .faultTolerant()
                .skip(ImportRowValidationException.class)
                .skip(org.springframework.batch.infrastructure.item.file.FlatFileParseException.class)
                .skipLimit(skipLimit)
                .listener(skipLogger)
                .build();
    }

    @Bean
    Job catalogModificationImportJob(JobRepository repository, Step catalogModificationImportStep,
                                     CatalogImportJobListener listener) {
        return new JobBuilder("catalogModificationImportJob", repository)
                .listener(listener)
                .start(catalogModificationImportStep)
                .build();
    }
}
