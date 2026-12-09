package org.ikigaidigital.application.service;

import org.ikigaidigital.application.port.in.RetrieveTimeDepositsUseCase;
import org.ikigaidigital.application.port.in.TimeDepositView;
import org.ikigaidigital.application.port.in.UpdateBalancesUseCase;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.application.port.out.WithdrawalRepository;
import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.TimeDepositCalculator;
import org.ikigaidigital.domain.Withdrawal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TimeDepositService implements RetrieveTimeDepositsUseCase, UpdateBalancesUseCase {

    private static final Logger log = LoggerFactory.getLogger(TimeDepositService.class);

    private final TimeDepositRepository timeDeposits;
    private final WithdrawalRepository withdrawals;
    private final TimeDepositCalculator calculator;

    public TimeDepositService(TimeDepositRepository timeDeposits, WithdrawalRepository withdrawals,
                              TimeDepositCalculator calculator) {
        this.timeDeposits = timeDeposits;
        this.withdrawals = withdrawals;
        this.calculator = calculator;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimeDepositView> retrieveAll() {
        return withWithdrawals(timeDeposits.findAll());
    }

    @Override
    @Transactional
    public List<TimeDepositView> updateBalances(LocalDate asOfDate) {
        List<TimeDeposit> deposits = timeDeposits.findAllForUpdate();
        calculator.updateBalance(deposits, asOfDate);
        timeDeposits.saveAll(deposits);
        log.info("Monthly interest run as of {}: {} time deposits processed", asOfDate, deposits.size());
        // Read back what was stored, so the response shows the persisted (2-decimal) balances.
        return withWithdrawals(timeDeposits.findAll());
    }

    private List<TimeDepositView> withWithdrawals(List<TimeDeposit> deposits) {
        Map<Integer, List<Withdrawal>> byDeposit = withdrawals.findAll().stream()
                .collect(Collectors.groupingBy(Withdrawal::timeDepositId));
        return deposits.stream()
                .map(deposit -> new TimeDepositView(deposit, byDeposit.getOrDefault(deposit.getId(), List.of())))
                .toList();
    }
}
