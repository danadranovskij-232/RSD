package com.example.pz12dranovskiy.exception;

/**
 * Очікувана (програмно передбачена) помилка під час формування звіту,
 * напр. порожня або пошкоджена таблиця. Таку помилку треба не лише залоговати
 * в консоль, а й повідомити окремим листом на пошту, не надсилаючи "звіт з нулями".
 */
public class AbsenceReportException extends RuntimeException {

    public AbsenceReportException(String message) {
        super(message);
    }

    public AbsenceReportException(String message, Throwable cause) {
        super(message, cause);
    }
}
