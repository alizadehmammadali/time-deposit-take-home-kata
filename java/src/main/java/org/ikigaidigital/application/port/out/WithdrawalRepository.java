package org.ikigaidigital.application.port.out;

import org.ikigaidigital.domain.Withdrawal;

import java.util.List;

public interface WithdrawalRepository {

    /** All withdrawals, ordered by time deposit, date and id. */
    List<Withdrawal> findAll();
}
