package org.ikigaidigital.adapter.in.web;

import org.ikigaidigital.adapter.in.web.api.TimeDepositsApi;
import org.ikigaidigital.adapter.in.web.model.TimeDepositDto;
import org.ikigaidigital.application.port.in.RetrieveTimeDepositsUseCase;
import org.ikigaidigital.application.port.in.UpdateBalancesUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** REST adapter implementing the interface generated from {@code time-deposits.yaml}. */
@RestController
class TimeDepositController implements TimeDepositsApi {

    private final RetrieveTimeDepositsUseCase retrieveTimeDeposits;
    private final UpdateBalancesUseCase updateBalances;
    private final TimeDepositDtoMapper mapper;
    private final Clock clock;

    TimeDepositController(RetrieveTimeDepositsUseCase retrieveTimeDeposits, UpdateBalancesUseCase updateBalances,
                          TimeDepositDtoMapper mapper, Clock clock) {
        this.retrieveTimeDeposits = retrieveTimeDeposits;
        this.updateBalances = updateBalances;
        this.mapper = mapper;
        this.clock = clock;
    }

    @Override
    public ResponseEntity<List<TimeDepositDto>> getTimeDeposits() {
        return ResponseEntity.ok(mapper.toDtos(retrieveTimeDeposits.retrieveAll()));
    }

    @Override
    public ResponseEntity<List<TimeDepositDto>> updateBalances(LocalDate asOfDate) {
        LocalDate effectiveDate = asOfDate != null ? asOfDate : LocalDate.now(clock);
        return ResponseEntity.ok(mapper.toDtos(updateBalances.updateBalances(effectiveDate)));
    }
}
