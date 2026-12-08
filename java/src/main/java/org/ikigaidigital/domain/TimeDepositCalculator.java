package org.ikigaidigital.domain;

import org.ikigaidigital.domain.interest.InterestPlans;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Adds one month of interest to each deposit, according to its plan.
 * Behaviour is identical to the original implementation; the plan-specific rules
 * now live in {@link org.ikigaidigital.domain.interest.InterestPlan} implementations.
 */
public class TimeDepositCalculator {

    private final InterestPlans interestPlans;

    public TimeDepositCalculator() {
        this(InterestPlans.standard());
    }

    public TimeDepositCalculator(InterestPlans interestPlans) {
        this.interestPlans = interestPlans;
    }

    public void updateBalance(List<TimeDeposit> deposits, LocalDate asOfDate) {
        for (TimeDeposit deposit : deposits) {
            long ageInDays = ChronoUnit.DAYS.between(deposit.getOpenedDate(), asOfDate);
            double interest = interestPlans.find(deposit.getPlanType())
                    .map(plan -> plan.monthlyInterest(deposit.getBalance(), ageInDays))
                    .orElse(0.0);

            double roundedInterest = new BigDecimal(interest).setScale(2, RoundingMode.HALF_UP).doubleValue();
            deposit.setBalance(deposit.getBalance() + roundedInterest);
            if (interest > 0) {
                deposit.setLastInterestAppliedDate(asOfDate);
            }
        }
    }
}
