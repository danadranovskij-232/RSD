package com.example.pz12dranovskiy.runner;

import com.example.pz12dranovskiy.scheduler.AbsenceReportScheduler;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("manual-run")
public class ManualRunCommandLineRunner implements CommandLineRunner {

    private final AbsenceReportScheduler scheduler;

    public ManualRunCommandLineRunner(AbsenceReportScheduler scheduler) {
        this.scheduler = scheduler;
    }

    @Override
    public void run(String... args) {
        scheduler.runDailyReport();
    }
}