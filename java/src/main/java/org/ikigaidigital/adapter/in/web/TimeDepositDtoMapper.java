package org.ikigaidigital.adapter.in.web;

import org.ikigaidigital.adapter.in.web.model.TimeDepositDto;
import org.ikigaidigital.adapter.in.web.model.WithdrawalDto;
import org.ikigaidigital.application.port.in.TimeDepositView;
import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.Withdrawal;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
class TimeDepositDtoMapper {

    List<TimeDepositDto> toDtos(List<TimeDepositView> views) {
        return views.stream().map(this::toDto).toList();
    }

    private TimeDepositDto toDto(TimeDepositView view) {
        TimeDeposit deposit = view.deposit();
        return new TimeDepositDto()
                .id(deposit.getId())
                .planType(deposit.getPlanType())
                .balance(deposit.getBalance())
                .openedDate(deposit.getOpenedDate())
                .lastInterestAppliedDate(deposit.getLastInterestAppliedDate())
                .withdrawals(view.withdrawals().stream().map(this::toDto).toList());
    }

    private WithdrawalDto toDto(Withdrawal withdrawal) {
        return new WithdrawalDto()
                .id(withdrawal.id())
                .amount(withdrawal.amount())
                .date(withdrawal.date());
    }
}
