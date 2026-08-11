package com.example.pz12dranovskiy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import com.example.pz12dranovskiy.model.AbsenceCategory;
import com.example.pz12dranovskiy.model.AbsenceRecord;
import com.example.pz12dranovskiy.model.InvalidMarker;
import org.junit.jupiter.api.Test;

class AbsenceFilterServiceTest {

    private final AbsenceFilterService service = new AbsenceFilterService();

    private static AbsenceRecord record(String date, String name) {
        return new AbsenceRecord("КН-32", name, LocalDate.parse(date), AbsenceCategory.SICK);
    }

    private static InvalidMarker marker(String date, String name, String raw) {
        return new InvalidMarker("КН-32", name, LocalDate.parse(date), raw);
    }

    @Test
    void filterByLastDayKeepsOnlyLatestDate() {
        List<AbsenceRecord> records = List.of(
                record("2026-08-10", "Іваненко Іван"),
                record("2026-08-19", "Петренко Петро"),
                record("2026-08-19", "Сидоренко Сидір")
        );

        List<AbsenceRecord> result = service.filterByLastDay(records);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(r -> r.date().equals(LocalDate.of(2026, 8, 19))));
    }

    @Test
    void emptyListIsSafe() {
        assertTrue(service.filterByLastDay(List.of()).isEmpty());
    }

    @Test
    void invalidMarkersFilteredByDay() {
        List<InvalidMarker> markers = List.of(
                marker("2026-08-10", "Іваненко Іван", "хз"),
                marker("2026-08-11", "Драновський Данило", "Драновський")
        );

        List<InvalidMarker> result = service.filterInvalidMarkers(
                markers, LocalDate.of(2026, 8, 11), "day");

        assertEquals(1, result.size());
        assertEquals("Драновський Данило", result.get(0).fullName());
    }

    @Test
    void invalidMarkersKeptForNonePeriod() {
        List<InvalidMarker> markers = List.of(
                marker("2026-08-10", "Іваненко Іван", "хз")
        );

        List<InvalidMarker> result = service.filterInvalidMarkers(
                markers, LocalDate.of(2026, 8, 11), "none");

        assertEquals(markers, result);
    }

    @Test
    void invalidMarkersFilteredByLastDay() {
        List<InvalidMarker> markers = List.of(
                marker("2026-08-10", "Іваненко Іван", "хз"),
                marker("2026-08-19", "Драновський Данило", "Драновський")
        );

        List<InvalidMarker> result = service.filterInvalidMarkers(
                markers, LocalDate.of(2026, 8, 11), "last-day");

        assertEquals(1, result.size());
        assertEquals(LocalDate.of(2026, 8, 19), result.get(0).date());
    }
}