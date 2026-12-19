package com.monetra.monetra.shared.domain.exception;

import java.time.LocalDate;

/**
 * Thrown when the start date of a range is after its end date.
 */
public class InvalidDateRangeException extends DomainValidationException {

    public InvalidDateRangeException(LocalDate from, LocalDate to) {
        super("date-range.invalid", "Date range start " + from + " must not be after its end " + to);
    }
}
