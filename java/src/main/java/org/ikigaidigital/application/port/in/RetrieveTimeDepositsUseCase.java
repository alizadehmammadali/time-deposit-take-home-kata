package org.ikigaidigital.application.port.in;

import java.util.List;

public interface RetrieveTimeDepositsUseCase {

    /** All time deposits with their withdrawals, ordered by id. */
    List<TimeDepositView> retrieveAll();
}
