package org.ikigaidigital.application.port.in;

import java.time.LocalDate;
import java.util.List;

public interface UpdateBalancesUseCase {

    /**
     * Runs one monthly interest calculation for every time deposit and persists the result.
     *
     * @param asOfDate the date the interest is calculated for
     * @return all time deposits after the update, ordered by id
     */
    List<TimeDepositView> updateBalances(LocalDate asOfDate);
}
