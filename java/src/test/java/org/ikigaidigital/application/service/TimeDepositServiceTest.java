package org.ikigaidigital.application.service;

import org.ikigaidigital.application.port.in.TimeDepositView;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.application.port.out.WithdrawalRepository;
import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.TimeDepositCalculator;
import org.ikigaidigital.domain.Withdrawal;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TimeDepositServiceTest {

    private static final LocalDate OPENED = LocalDate.of(2024, 1, 1);

    private final InMemoryTimeDeposits timeDeposits = new InMemoryTimeDeposits();
    private final InMemoryWithdrawals withdrawals = new InMemoryWithdrawals();
    private final TimeDepositService service =
            new TimeDepositService(timeDeposits, withdrawals, new TimeDepositCalculator());

    @Test
    void retrievesDepositsWithTheirOwnWithdrawals() {
        timeDeposits.add(new TimeDeposit(1, "basic", 1000.00, OPENED));
        timeDeposits.add(new TimeDeposit(2, "premium", 2000.00, OPENED));
        Withdrawal withdrawal = new Withdrawal(10, 2, new BigDecimal("150.00"), LocalDate.of(2024, 3, 1));
        withdrawals.add(withdrawal);

        List<TimeDepositView> views = service.retrieveAll();

        assertThat(views).hasSize(2);
        assertThat(views.get(0).withdrawals()).isEmpty();
        assertThat(views.get(1).withdrawals()).containsExactly(withdrawal);
    }

    @Test
    void updatesBalancesAndSavesThem() {
        timeDeposits.add(new TimeDeposit(1, "basic", 1234567.00, OPENED));
        timeDeposits.add(new TimeDeposit(2, "premium", 10000.00, OPENED));
        LocalDate asOfDate = LocalDate.of(2024, 2, 15);

        List<TimeDepositView> views = service.updateBalances(asOfDate);

        assertThat(timeDeposits.saveCalls).isEqualTo(1);
        assertThat(timeDeposits.lockedReads).isEqualTo(1);
        assertThat(views).extracting(view -> view.deposit().getBalance())
                .containsExactly(1235595.81, 10000.00);
        assertThat(views).extracting(view -> view.deposit().getLastInterestAppliedDate())
                .containsExactly(asOfDate, null);
    }

    private static final class InMemoryTimeDeposits implements TimeDepositRepository {

        private final List<TimeDeposit> deposits = new ArrayList<>();
        private int lockedReads;
        private int saveCalls;

        void add(TimeDeposit deposit) {
            deposits.add(deposit);
        }

        @Override
        public List<TimeDeposit> findAll() {
            return List.copyOf(deposits);
        }

        @Override
        public List<TimeDeposit> findAllForUpdate() {
            lockedReads++;
            return List.copyOf(deposits);
        }

        @Override
        public void saveAll(List<TimeDeposit> updated) {
            saveCalls++;
        }
    }

    private static final class InMemoryWithdrawals implements WithdrawalRepository {

        private final List<Withdrawal> withdrawals = new ArrayList<>();

        void add(Withdrawal withdrawal) {
            withdrawals.add(withdrawal);
        }

        @Override
        public List<Withdrawal> findAll() {
            return List.copyOf(withdrawals);
        }
    }
}
