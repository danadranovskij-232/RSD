package com.example.pz12dranovskiy.scheduler;

import java.time.LocalDate;
import java.util.List;

import com.example.pz12dranovskiy.config.AppProperties;
import com.example.pz12dranovskiy.exception.AbsenceReportException;
import com.example.pz12dranovskiy.model.AbsenceRecord;
import com.example.pz12dranovskiy.model.InvalidMarker;
import com.example.pz12dranovskiy.reader.AbsenceTable;
import com.example.pz12dranovskiy.reader.GoogleSheetsReader;
import com.example.pz12dranovskiy.service.AbsenceFilterService;
import com.example.pz12dranovskiy.service.EmailSenderService;
import com.example.pz12dranovskiy.service.ReportBuilderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AbsenceReportScheduler {

    private static final Logger log = LoggerFactory.getLogger(AbsenceReportScheduler.class);

    private final GoogleSheetsReader reader;
    private final ReportBuilderService reportBuilder;
    private final EmailSenderService emailSender;
    private final AbsenceFilterService filterService;
    private final AppProperties props;

    public AbsenceReportScheduler(GoogleSheetsReader reader,
                                  ReportBuilderService reportBuilder,
                                  EmailSenderService emailSender,
                                  AbsenceFilterService filterService,
                                  AppProperties props) {
        this.reader = reader;
        this.reportBuilder = reportBuilder;
        this.emailSender = emailSender;
        this.filterService = filterService;
        this.props = props;
    }

    @Scheduled(cron = "${app.report.cron}")
    public void runDailyReport() {
        try {
            String filterPeriod = props.getReport().getFilterPeriod();
            LocalDate reportDate = LocalDate.now();
            AbsenceTable table = reader.readAbsenceRecords();
            List<AbsenceRecord> records = filterService.filter(
                    table.records(), reportDate, filterPeriod);
            List<InvalidMarker> invalidMarkers = filterService.filterInvalidMarkers(
                    table.invalidMarkers(), reportDate, filterPeriod);

            // для "last-day" у темі/заголовку вказуємо реальну останню дату з даних
            if ("last-day".equalsIgnoreCase(filterPeriod) && !records.isEmpty()) {
                reportDate = records.get(0).date();
            }

            if (!invalidMarkers.isEmpty()) {
                log.warn("Виявлено невірні позначки (поза пулом відомих), їх додано у звіт: {}",
                        invalidMarkers);
            }

            String subject = "Звіт про відсутність за " + reportDate;
            if (props.getReport().isHtml()) {
                emailSender.sendHtmlReport(subject,
                        reportBuilder.buildHtmlReport(records, reportDate, invalidMarkers));
            } else {
                emailSender.sendPlainTextReport(subject,
                        reportBuilder.buildTextReport(records, reportDate, invalidMarkers));
            }
            log.info("Звіт про відсутність успішно надіслано, записів: {}", records.size());
        } catch (AbsenceReportException e) {
            // очікувана помилка (порожня/пошкоджена таблиця тощо):
            // "звіт з нулями" не шлемо, а повідомляємо і в консоль, і на пошту
            notifyAboutProblem(e.getMessage());
        } catch (Exception e) {
            // не даємо cron-джобі "тихо померти" — обов'язково логуємо
            log.error("Помилка формування/надсилання звіту про відсутність", e);
        }
    }

    /**
     * Повідомлення про очікувану помилку: спочатку лог у консоль (обов'язково),
     * потім спроба надіслати окреме повідомлення на пошту.
     */
    private void notifyAboutProblem(String description) {
        log.error("Звіт не сформовано: {}", description);
        try {
            emailSender.sendErrorNotification("Помилка формування звіту про відсутність", description);
            log.info("Повідомлення про помилку надіслано на пошту.");
        } catch (Exception e) {
            // якщо і пошта недоступна — залишаємося хоча б з логом у консолі
            log.error("Не вдалося надіслати повідомлення про помилку на пошту", e);
        }
    }
}