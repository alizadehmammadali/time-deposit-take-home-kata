package org.ikigaidigital.domain.interest;

import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.TimeDepositCalculator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class InterestPlansTest {

    @Test
    void standardPlansCoverBasicStudentAndPremium() {
        InterestPlans plans = InterestPlans.standard();

        assertThat(plans.find("basic")).containsInstanceOf(BasicPlan.class);
        assertThat(plans.find("student")).containsInstanceOf(StudentPlan.class);
        assertThat(plans.find("premium")).containsInstanceOf(PremiumPlan.class);
        assertThat(plans.find("gold")).isEmpty();
        assertThat(plans.find(null)).isEmpty();
    }

    @Test
    void rejectsTwoPlansForTheSameType() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> InterestPlans.of(List.of(new BasicPlan(), new BasicPlan())))
                .withMessageContaining("basic");
    }

    @Test
    void calculatorUsesANewlyRegisteredPlan() {
        InterestPlan gold = new AnnualRatePlan("gold", 0.12) {
            @Override
            protected boolean isEligible(long ageInDays) {
                return ageInDays > 0;
            }
        };
        TimeDepositCalculator calculator = new TimeDepositCalculator(InterestPlans.of(List.of(gold)));
        TimeDeposit deposit = new TimeDeposit(1, "gold", 1000.00, LocalDate.of(2024, 1, 1));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 1, 2));

        assertThat(deposit.getBalance()).isEqualTo(1010.00);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 1, 2));
    }
}
