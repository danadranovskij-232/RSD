package com.example.pz12dranovskiy.model;

import java.util.Set;

public enum AbsenceCategory {

    SICK("хворий", "хворий", "х", "хв"),
    MEDIC("санчастина", "санчастина", "сч"),
    TRIP("відрядження", "відрядження", "вд"),
    VACATION("відпустка", "відпустка", "вп"),
    PRESENT("Присутній");

    private final String displayName;
    private final Set<String> labels;

    AbsenceCategory(String displayName, String... labels) {
        this.displayName = displayName;
        this.labels = labels.length == 0 ? Set.of() : Set.of(labels);
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Розпізнає категорію за текстом клітинки. Порожньо/пробіли → PRESENT.
     * Невідома позначка → null (щоб не рахувати курсанта "присутнім" —
     * про неї повідомить розділ "Невірні позначки" у звіті).
     */
    public static AbsenceCategory fromCellValue(String raw) {
        if (raw == null) {
            return PRESENT;
        }
        String v = raw.trim().toLowerCase();
        if (v.isEmpty()) {
            return PRESENT;
        }
        for (AbsenceCategory c : values()) {
            if (c == PRESENT) {
                continue;
            }
            if (c.labels.contains(v)) {
                return c;
            }
        }
        // невідома позначка — сигналізуємо про проблему, не рахуємо як PRESENT
        return null;
    }
}
