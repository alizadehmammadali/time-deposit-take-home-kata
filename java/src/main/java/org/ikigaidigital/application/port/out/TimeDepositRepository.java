package org.ikigaidigital.application.port.out;

import org.ikigaidigital.domain.TimeDeposit;

import java.util.List;

public interface TimeDepositRepository {

    /** All time deposits, ordered by id. */
    List<TimeDeposit> findAll();

    /** All time deposits, ordered by id, locked until the current transaction ends. */
    List<TimeDeposit> findAllForUpdate();

    /** Persists the balance and the last interest date of each deposit. */
    void saveAll(List<TimeDeposit> deposits);
}
