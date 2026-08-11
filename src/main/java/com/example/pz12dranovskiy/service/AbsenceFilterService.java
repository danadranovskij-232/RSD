package com.example.pz12dranovskiy.service;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;

import com.example.pz12dranovskiy.model.AbsenceRecord;
import com.example.pz12dranovskiy.model.InvalidMarker;
import org.springframework.stereotype.Service;

@Service
public class AbsenceFilterService {

    private static final WeekFields WEEK_FIELDS = WeekFields.of(Locale.UK);

    /** Лишає записи тільки за вказаний день. */
    public List<AbsenceRecord> filterByDay(List<AbsenceRecord> records, LocalDate day) {
        return records.stream()
                .filter(r -> r.date().equals(day))
                .toList();
    }

    /** Лишає записи за поточний ISO-тиждень (понеділок-неділя), що містить reference date. */
    public List<AbsenceRecord> filterByWeek(List<AbsenceRecord> records, LocalDate referenceDate) {
        int weekNumber = referenceDate.get(WEEK_FIELDS.weekOfWeekBasedYear());
        int weekYear = referenceDate.get(WEEK_FIELDS.weekBasedYear());
        return records.stream()
                .filter(r -> r.date().get(WEEK_FIELDS.weekOfWeekBasedYear()) == weekNumber
                        && r.date().get(WEEK_FIELDS.weekBasedYear()) == weekYear)
                .toList();
    }

    /** Лишає тільки записи за останній заповнений день (найпізнішу дату в даних). */
    public List<AbsenceRecord> filterByLastDay(List<AbsenceRecord> records) {
        LocalDate lastDate = records.stream()
                .map(AbsenceRecord::date)
                .max(LocalDate::compareTo)
                .orElse(null);
        if (lastDate == null) {
            return List.of();
        }
        return records.stream()
                .filter(r -> r.date().equals(lastDate))
                .toList();
    }

    /** Застосовує фільтр за конфігурацією: none | day | week | last-day. */
    public List<AbsenceRecord> filter(List<AbsenceRecord> records, LocalDate referenceDate, String period) {
        if (period == null) {
            return records;
        }
        return switch (period.toLowerCase()) {
            case "day" -> filterByDay(records, referenceDate);
            case "week" -> filterByWeek(records, referenceDate);
            case "last-day" -> filterByLastDay(records);
            default -> records;
        };
    }

    /**
     * Фільтрує невірні позначки тим самим періодом, що й звіт,
     * щоб розділ "Невірні позначки" відповідав періоду звіту.
     */
    public List<InvalidMarker> filterInvalidMarkers(List<InvalidMarker> markers,
                                                    LocalDate referenceDate, String period) {
        if (markers == null || period == null) {
            return markers;
        }
        return switch (period.toLowerCase()) {
            case "day" -> markers.stream()
                    .filter(m -> m.date().equals(referenceDate))
                    .toList();
            case "week" -> {
                int weekNumber = referenceDate.get(WEEK_FIELDS.weekOfWeekBasedYear());
                int weekYear = referenceDate.get(WEEK_FIELDS.weekBasedYear());
                yield markers.stream()
                        .filter(m -> m.date().get(WEEK_FIELDS.weekOfWeekBasedYear()) == weekNumber
                                && m.date().get(WEEK_FIELDS.weekBasedYear()) == weekYear)
                        .toList();
            }
            case "last-day" -> {
                LocalDate lastDate = markers.stream()
                        .map(InvalidMarker::date)
                        .max(LocalDate::compareTo)
                        .orElse(null);
                yield lastDate == null ? List.of()
                        : markers.stream().filter(m -> m.date().equals(lastDate)).toList();
            }
            default -> markers;
        };
    }
}
