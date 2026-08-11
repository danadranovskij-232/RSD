package com.example.pz12dranovskiy.reader;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import com.example.pz12dranovskiy.config.AppProperties;
import com.example.pz12dranovskiy.exception.AbsenceReportException;
import com.example.pz12dranovskiy.model.AbsenceCategory;
import com.example.pz12dranovskiy.model.AbsenceRecord;
import com.example.pz12dranovskiy.model.InvalidMarker;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class GoogleSheetsReader {

    private static final String APP_NAME = "Absence Tracker";
    private static final DateTimeFormatter DOT_DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final AppProperties props;

    public GoogleSheetsReader(AppProperties props) {
        this.props = props;
    }

    /**
     * Читає таблицю: перший рядок — дати (з 3-ї колонки), далі кожен рядок:
     * [Група, ПІП, значення_дата1, значення_дата2, ...].
     * Значення поза пулом відомих позначок не вважається "присутністю" —
     * воно потрапляє у список невірних позначок.
     */
    public AbsenceTable readAbsenceRecords() throws IOException, GeneralSecurityException {
        Sheets service = buildSheetsService();
        ValueRange response = service.spreadsheets().values()
                .get(props.getGoogle().getSpreadsheetId(), props.getGoogle().getRange())
                .execute();

        List<List<Object>> rows = response.getValues();
        List<AbsenceRecord> result = new ArrayList<>();
        List<InvalidMarker> invalidMarkers = new ArrayList<>();

        if (rows == null || rows.isEmpty()) {
            throw new AbsenceReportException(
                    "Таблиця Google Sheets порожня — дані відсутні. Звіт не сформовано.");
        }

        List<Object> header = rows.get(0);
        if (header == null || header.size() < 3) {
            throw new AbsenceReportException(
                    "Таблиця пошкоджена: заголовок не містить колонок [Група, ПІП, дати...]. Звіт не сформовано.");
        }

        boolean hasDateColumn = false;
        for (int c = 2; c < header.size(); c++) {
            if (parseDate(getCell(header, c)) != null) {
                hasDateColumn = true;
                break;
            }
        }
        if (!hasDateColumn) {
            throw new AbsenceReportException(
                    "Таблиця пошкоджена: заголовок не містить жодної колонки з датою. Звіт не сформовано.");
        }

        for (int r = 1; r < rows.size(); r++) {
            List<Object> row = rows.get(r);
            if (row == null || row.isEmpty()) {
                continue; // захист від порожнього рядка
            }

            String group = getCell(row, 0);
            String fullName = getCell(row, 1);
            if (group.isBlank() || fullName.isBlank()) {
                continue;
            }

            for (int c = 2; c < header.size(); c++) {
                LocalDate date = parseDate(getCell(header, c));
                if (date == null) {
                    continue; // заголовок не є датою — пропускаємо колонку
                }

                String cellValue = getCell(row, c);
                AbsenceCategory category = AbsenceCategory.fromCellValue(cellValue);
                if (category == null) {
                    invalidMarkers.add(new InvalidMarker(group, fullName, date, cellValue));
                    continue; // не рахуємо як присутність — повідомимо у звіті
                }
                result.add(new AbsenceRecord(group, fullName, date, category));
            }
        }
        if (result.isEmpty()) {
            throw new AbsenceReportException(
                    "Таблиця пошкоджена або порожня: не знайдено жодного запису про студентів. Звіт не сформовано.");
        }
        return new AbsenceTable(result, invalidMarkers);
    }

    private String getCell(List<Object> row, int idx) {
        return idx < row.size() && row.get(idx) != null ? row.get(idx).toString().trim() : "";
    }

    /** Розпізнає дату з заголовка колонки: ISO (2026-08-11), dd.MM.yyyy або з часовою частиною. */
    static LocalDate parseDate(String raw) {
        if (raw == null) {
            return null;
        }
        String v = raw.trim();
        if (v.isEmpty()) {
            return null;
        }
        int timeIdx = Math.max(v.indexOf('T'), v.indexOf(' '));
        if (timeIdx > 0) {
            v = v.substring(0, timeIdx);
        }
        try {
            return LocalDate.parse(v);
        } catch (DateTimeParseException e) {
            // спробуємо dd.MM.yyyy
        }
        try {
            return LocalDate.parse(v, DOT_DATE_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private Sheets buildSheetsService() throws IOException, GeneralSecurityException {
        GoogleCredentials credentials;
        try (InputStream in = new ClassPathResource(
                props.getGoogle().getCredentialsPath().replace("classpath:", ""))
                .getInputStream()) {
            credentials = GoogleCredentials.fromStream(in)
                    .createScoped(List.of(SheetsScopes.SPREADSHEETS_READONLY));
        }
        return new Sheets.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                new HttpCredentialsAdapter(credentials))
                .setApplicationName(APP_NAME)
                .build();
    }
}
