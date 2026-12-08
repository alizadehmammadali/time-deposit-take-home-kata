package org.ikigaidigital.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Money taken out of a time deposit. Recorded for reporting; it does not affect interest. */
public record Withdrawal(int id, int timeDepositId, BigDecimal amount, LocalDate date) {
}
