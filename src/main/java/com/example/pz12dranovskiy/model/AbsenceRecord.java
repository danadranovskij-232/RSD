package com.example.pz12dranovskiy.model;

import java.time.LocalDate;

public record AbsenceRecord(
        String group,
        String fullName,
        LocalDate date,
        AbsenceCategory category
) {
}
