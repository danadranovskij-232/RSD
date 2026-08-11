package com.example.pz12dranovskiy.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class AbsenceCategoryTest {

    @Test
    void recognizesFullAndShortLabels() {
        assertEquals(AbsenceCategory.SICK, AbsenceCategory.fromCellValue("хворий"));
        assertEquals(AbsenceCategory.SICK, AbsenceCategory.fromCellValue("х"));
        assertEquals(AbsenceCategory.SICK, AbsenceCategory.fromCellValue("хв"));
        assertEquals(AbsenceCategory.MEDIC, AbsenceCategory.fromCellValue("санчастина"));
        assertEquals(AbsenceCategory.MEDIC, AbsenceCategory.fromCellValue("сч"));
        assertEquals(AbsenceCategory.TRIP, AbsenceCategory.fromCellValue("вд"));
        assertEquals(AbsenceCategory.VACATION, AbsenceCategory.fromCellValue("вп"));
        assertEquals(AbsenceCategory.SICK, AbsenceCategory.fromCellValue("ХВОРИЙ"));
    }

    @Test
    void emptyValuesArePresent() {
        assertEquals(AbsenceCategory.PRESENT, AbsenceCategory.fromCellValue(""));
        assertEquals(AbsenceCategory.PRESENT, AbsenceCategory.fromCellValue("   "));
        assertEquals(AbsenceCategory.PRESENT, AbsenceCategory.fromCellValue(null));
    }

    @Test
    void unknownValueIsNotSilentlyPresent() {
        // поза пулом відомих позначок — сигналізуємо, а не рахуємо "присутнім"
        assertNull(AbsenceCategory.fromCellValue("щось незрозуміле"));
        assertNull(AbsenceCategory.fromCellValue("Драновський"));
    }
}