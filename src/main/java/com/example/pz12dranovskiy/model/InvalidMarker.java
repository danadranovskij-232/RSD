package com.example.pz12dranovskiy.model;

import java.time.LocalDate;

/**
 * Невірна позначка в клітинці таблиці: значення поза пулом відомих позначок.
 * Такого курсанта не рахуємо ні присутнім, ні відсутнім — про проблему
 * повідомляємо окремим розділом у кінці звіту.
 */
public record InvalidMarker(
        String group,
        String fullName,
        LocalDate date,
        String rawValue
) {
}
