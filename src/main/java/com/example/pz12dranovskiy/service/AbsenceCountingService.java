package com.example.pz12dranovskiy.service;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import com.example.pz12dranovskiy.model.AbsenceCategory;
import com.example.pz12dranovskiy.model.AbsenceRecord;
import org.springframework.stereotype.Service;

@Service
public class AbsenceCountingService {

    /** Загальна кількість по кожній категорії (без урахування PRESENT). */
    public Map<AbsenceCategory, Long> countByCategory(List<AbsenceRecord> records) {
        return records.stream()
                .filter(r -> r.category() != AbsenceCategory.PRESENT)
                .collect(Collectors.groupingBy(AbsenceRecord::category, Collectors.counting()));
    }

    /** Кількість по категоріях у розрізі груп: Група -> (Категорія -> Кількість). */
    public Map<String, Map<AbsenceCategory, Long>> countByGroupAndCategory(List<AbsenceRecord> records) {
        return records.stream()
                .filter(r -> r.category() != AbsenceCategory.PRESENT)
                .collect(Collectors.groupingBy(AbsenceRecord::group,
                        Collectors.groupingBy(AbsenceRecord::category, Collectors.counting())));
    }

    /** Списки ПІП по категоріях (для всього звіту, дублікати ПІП за різні дати прибираємо). */
    public Map<AbsenceCategory, List<String>> namesByCategory(List<AbsenceRecord> records) {
        return records.stream()
                .filter(r -> r.category() != AbsenceCategory.PRESENT)
                .collect(Collectors.groupingBy(AbsenceRecord::category,
                        Collectors.mapping(AbsenceRecord::fullName,
                                Collectors.collectingAndThen(Collectors.toCollection(TreeSet::new),
                                        ArrayList::new))));
    }

    /** Списки ПІП по категоріях у розрізі груп (відсортовано за групою та іменем). */
    public Map<String, Map<AbsenceCategory, List<String>>> namesByGroupAndCategory(List<AbsenceRecord> records) {
        Map<String, Map<AbsenceCategory, List<String>>> result = new TreeMap<>();
        for (AbsenceRecord r : records) {
            if (r.category() == AbsenceCategory.PRESENT) {
                continue;
            }
            result.computeIfAbsent(r.group(), g -> new EnumMap<>(AbsenceCategory.class))
                    .computeIfAbsent(r.category(), c -> new ArrayList<>())
                    .add(r.fullName());
        }
        // унікалізація + сортування імен усередині кожної категорії
        result.values().forEach(byCategory -> byCategory.replaceAll((cat, names) ->
                names.stream().distinct().sorted().toList()));
        return result;
    }
}
