package com.example.pz12dranovskiy.reader;

import java.util.List;

import com.example.pz12dranovskiy.model.AbsenceRecord;
import com.example.pz12dranovskiy.model.InvalidMarker;

/**
 * Результат читання таблиці: валідні записи + список невірних позначок,
 * які не потрапили у звіт, але про які треба повідомити.
 */
public record AbsenceTable(
        List<AbsenceRecord> records,
        List<InvalidMarker> invalidMarkers
) {
}
