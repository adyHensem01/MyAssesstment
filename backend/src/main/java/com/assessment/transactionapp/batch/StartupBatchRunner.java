package com.assessment.transactionapp.batch;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.batch.auto-run-on-startup", havingValue = "true")
public class StartupBatchRunner implements ApplicationRunner {

    private final BatchImportService batchImportService;

    @Override
    public void run(ApplicationArguments args) {
        log.info("app.batch.auto-run-on-startup=true -> running batch import on startup");
        batchImportService.importFromClasspath();
    }
}
