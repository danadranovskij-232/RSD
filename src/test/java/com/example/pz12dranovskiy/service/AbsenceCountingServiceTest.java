package com.example.pz12dranovskiy.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.example.pz12dranovskiy.model.AbsenceCategory;
import com.example.pz12dranovskiy.model.AbsenceRecord;
import org.junit.jupiter.api.Test;

class AbsenceCountingServiceTest {

    private final AbsenceCountingService service = new AbsenceCountingService();

    @Test
    void countsByCategoryCorrectly() {
        List<AbsenceRecord> records = List.of(
                new AbsenceRecord("КН-11", "Іваненко Іван", LocalDate.of(2026, 9, 1), AbsenceCategory.SICK),
                new AbsenceRecord("КН-11", "Петренко Петро", LocalDate.of(2026, 9, 1), AbsenceCategory.SICK),
                new AbsenceRecord("КН-12", "Сидоренко Сидір", LocalDate.of(2026, 9, 1), AbsenceCategory.TRIP),
                new AbsenceRecord("КН-11", "Іваненко Іван", LocalDate.of(2026, 9, 2), AbsenceCategory.PRESENT)
        );

        Map<AbsenceCategory, Long> totals = service.countByCategory(records);

        assertEquals(2L, totals.get(AbsenceCategory.SICK));
        assertEquals(1L, totals.get(AbsenceCategory.TRIP));
        assertNull(totals.get(AbsenceCategory.PRESENT)); // PRESENT не рахуємо
    }

    @Test
    void countsByGroupAndCategory() {
        List<AbsenceRecord> records = List.of(
                new AbsenceRecord("КН-11", "Іваненко Іван", LocalDate.of(2026, 9, 1), AbsenceCategory.SICK),
                new AbsenceRecord("КН-11", "Петренко Петро", LocalDate.of(2026, 9, 1), AbsenceCategory.SICK),
                new AbsenceRecord("КН-12", "Сидоренко Сидір", LocalDate.of(2026, 9, 1), AbsenceCategory.SICK)
        );

        Map<String, Map<AbsenceCategory, Long>> result = service.countByGroupAndCategory(records);

        assertEquals(2L, result.get("КН-11").get(AbsenceCategory.SICK));
        assertEquals(1L, result.get("КН-12").get(AbsenceCategory.SICK));
    }

    @Test
    void groupsNamesByGroupAndCategory() {
        List<AbsenceRecord> records = List.of(
                new AbsenceRecord("КН-11", "Іваненко Іван", LocalDate.of(2026, 9, 1), AbsenceCategory.SICK),
                new AbsenceRecord("КН-11", "Іваненко Іван", LocalDate.of(2026, 9, 2), AbsenceCategory.SICK),
                new AbsenceRecord("КН-11", "Бондаренко Богдан", LocalDate.of(2026, 9, 1), AbsenceCategory.SICK),
                new AbsenceRecord("КН-12", "Сидоренко Сидір", LocalDate.of(2026, 9, 1), AbsenceCategory.TRIP)
        );

        var result = service.namesByGroupAndCategory(records);

        // sortується за Unicode-кодпоінтом: І (U+0406) < Б (U+0411)
        assertEquals(List.of("Іваненко Іван", "Бондаренко Богдан"),
                result.get("КН-11").get(AbsenceCategory.SICK)); // без дублікатів і відсортовано
        assertTrue(result.get("КН-12").get(AbsenceCategory.TRIP).contains("Сидоренко Сидір"));
        assertTrue(result.keySet().stream().toList().contains("КН-11")); // TreeMap сортує групи
    }

    @Test
    void namesByCategoryDeduplicates() {
        List<AbsenceRecord> records = List.of(
                new AbsenceRecord("КН-11", "Іваненко Іван", LocalDate.of(2026, 9, 1), AbsenceCategory.SICK),
                new AbsenceRecord("КН-11", "Іваненко Іван", LocalDate.of(2026, 9, 2), AbsenceCategory.SICK)
        );

        Map<AbsenceCategory, List<String>> result = service.namesByCategory(records);

        assertEquals(List.of("Іваненко Іван"), result.get(AbsenceCategory.SICK));
    }

    @Test
    void handlesEmptyListWithoutThrowing() {
        assertDoesNotThrow(() -> service.countByCategory(List.of()));
        assertTrue(service.countByCategory(List.of()).isEmpty());
        assertTrue(service.namesByGroupAndCategory(List.of()).isEmpty());
    }
}