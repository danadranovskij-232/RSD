package com.example.pz12dranovskiy.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.example.pz12dranovskiy.model.AbsenceCategory;
import com.example.pz12dranovskiy.model.AbsenceRecord;
import com.example.pz12dranovskiy.model.InvalidMarker;
import org.springframework.stereotype.Service;

@Service
public class ReportBuilderService {

    private final AbsenceCountingService countingService;

    public ReportBuilderService(AbsenceCountingService countingService) {
        this.countingService = countingService;
    }

    public String buildTextReport(List<AbsenceRecord> records, LocalDate reportDate,
                                  List<InvalidMarker> invalidMarkers) {
        StringBuilder sb = new StringBuilder();
        sb.append("Звіт про відсутність студентів за ").append(reportDate).append("\n\n");

        Map<AbsenceCategory, Long> totals = countingService.countByCategory(records);
        sb.append("Загалом:\n");
        for (AbsenceCategory cat : AbsenceCategory.values()) {
            if (cat == AbsenceCategory.PRESENT) {
                continue;
            }
            sb.append(" - ").append(cat.getDisplayName()).append(": ")
                    .append(totals.getOrDefault(cat, 0L)).append("\n");
        }
        sb.append("\n");

        Map<String, Map<AbsenceCategory, List<String>>> byGroup =
                countingService.namesByGroupAndCategory(records);

        for (var groupEntry : byGroup.entrySet()) {
            sb.append("Група ").append(groupEntry.getKey()).append(":\n");
            for (AbsenceCategory cat : AbsenceCategory.values()) {
                if (cat == AbsenceCategory.PRESENT) {
                    continue;
                }
                List<String> names = groupEntry.getValue().getOrDefault(cat, List.of());
                if (names.isEmpty()) {
                    continue;
                }
            sb.append("  ").append(cat.getDisplayName()).append(": ")
                    .append(String.join(", ", names)).append("\n");
            }
            sb.append("\n");
        }
        appendInvalidMarkers(sb, invalidMarkers);
        // видаляємо зайвий порожній рядок у кінці
        while (sb.length() > 0 && sb.charAt(sb.length() - 1) == '\n') {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    /** Розділ у кінці звіту: курсанти з позначками поза пулом відомих. */
    private void appendInvalidMarkers(StringBuilder sb, List<InvalidMarker> invalidMarkers) {
        if (invalidMarkers == null || invalidMarkers.isEmpty()) {
            return;
        }
        sb.append("Невірні позначки:\n");
        for (InvalidMarker m : invalidMarkers) {
            sb.append(" - ").append(m.fullName()).append(" (").append(m.group())
                    .append(") — невірна позначка «").append(m.rawValue())
                    .append("» за ").append(m.date()).append("\n");
        }
        sb.append("\n");
    }

    /** Бонус +2: HTML-версія звіту (заголовки, списки). */
    public String buildHtmlReport(List<AbsenceRecord> records, LocalDate reportDate,
                                  List<InvalidMarker> invalidMarkers) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style=\"font-family: sans-serif;\">");
        sb.append("<h3>Звіт про відсутність студентів за ").append(reportDate).append("</h3>");

        Map<AbsenceCategory, Long> totals = countingService.countByCategory(records);
        sb.append("<h4>Загалом:</h4><ul>");
        for (AbsenceCategory cat : AbsenceCategory.values()) {
            if (cat == AbsenceCategory.PRESENT) {
                continue;
            }
            sb.append("<li>").append(cat.getDisplayName()).append(": ")
                    .append(totals.getOrDefault(cat, 0L)).append("</li>");
        }
        sb.append("</ul>");

        Map<String, Map<AbsenceCategory, List<String>>> byGroup =
                countingService.namesByGroupAndCategory(records);

        for (var groupEntry : byGroup.entrySet()) {
            sb.append("<h4>Група ").append(groupEntry.getKey()).append(":</h4><ul>");
            for (AbsenceCategory cat : AbsenceCategory.values()) {
                if (cat == AbsenceCategory.PRESENT) {
                    continue;
                }
                List<String> names = groupEntry.getValue().getOrDefault(cat, List.of());
                if (names.isEmpty()) {
                    continue;
                }
                sb.append("<li><b>").append(cat.getDisplayName()).append(":</b> ")
                        .append(String.join(", ", names)).append("</li>");
            }
            sb.append("</ul>");
        }
        appendInvalidMarkersHtml(sb, invalidMarkers);
        sb.append("</body></html>");
        return sb.toString();
    }

    /** Розділ у кінці HTML-звіту: курсанти з невірними позначками. */
    private void appendInvalidMarkersHtml(StringBuilder sb, List<InvalidMarker> invalidMarkers) {
        if (invalidMarkers == null || invalidMarkers.isEmpty()) {
            return;
        }
        sb.append("<h4 style=\"color:#b00020;\">Невірні позначки:</h4><ul>");
        for (InvalidMarker m : invalidMarkers) {
            sb.append("<li><b>").append(m.fullName()).append("</b> (").append(m.group())
                    .append(") — невірна позначка «").append(m.rawValue())
                    .append("» за ").append(m.date()).append("</li>");
        }
        sb.append("</ul>");
    }
}