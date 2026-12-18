package com.monetra.monetra.shared.domain.exception;

import java.time.YearMonth;

/**
 * Thrown when the start month of a range is after its end month.
 */
public class InvalidMonthRangeException extends DomainValidationException {

    public InvalidMonthRangeException(YearMonth from, YearMonth to) {
        super("month-range.invalid", "Month range start " + from + " must not be after its end " + to);
    }
}
