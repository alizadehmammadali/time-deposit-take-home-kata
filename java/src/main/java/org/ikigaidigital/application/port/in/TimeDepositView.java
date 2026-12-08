package org.ikigaidigital.application.port.in;

import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.Withdrawal;

import java.util.List;

/** A time deposit together with its withdrawals, as returned to callers of the use cases. */
public record TimeDepositView(TimeDeposit deposit, List<Withdrawal> withdrawals) {

    public TimeDepositView {
        withdrawals = List.copyOf(withdrawals);
    }
}
