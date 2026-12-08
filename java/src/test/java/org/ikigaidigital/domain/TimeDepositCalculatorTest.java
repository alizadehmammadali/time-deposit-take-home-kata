package org.ikigaidigital.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Characterization tests for the calculator that runs in production.
 * Every expected value is a literal captured from the original implementation,
 * so the tests pin its behaviour without re-implementing the formula.
 */
class TimeDepositCalculatorTest {

    private static final LocalDate OPENED = LocalDate.of(2024, 1, 1);

    private final TimeDepositCalculator calculator = new TimeDepositCalculator();

    @ParameterizedTest(name = "{0}, age {1} days -> balance {2}")
    @CsvSource({
            // planType, ageInDays, expectedBalance, interestApplied
            "basic,     0, 1234567.00, false",
            "basic,    30, 1234567.00, false",
            "basic,    31, 1235595.81, true",
            "basic,    45, 1235595.81, true",
            "basic,    46, 1235595.81, true",
            "basic,   365, 1235595.81, true",
            "basic,   366, 1235595.81, true",
            "basic,   400, 1235595.81, true",
            "student,   0, 1234567.00, false",
            "student,  30, 1234567.00, false",
            "student,  31, 1237653.42, true",
            "student,  45, 1237653.42, true",
            "student, 365, 1237653.42, true",
            "student, 366, 1234567.00, false",
            "student, 400, 1234567.00, false",
            "premium,   0, 1234567.00, false",
            "premium,  30, 1234567.00, false",
            "premium,  31, 1234567.00, false",
            "premium,  45, 1234567.00, false",
            "premium,  46, 1239711.03, true",
            "premium, 365, 1239711.03, true",
            "premium, 400, 1239711.03, true",
            "gold,     31, 1234567.00, false",
            "gold,    400, 1234567.00, false"
    })
    @DisplayName("applies one month of interest according to plan and age")
    void appliesMonthlyInterestByPlanAndAge(String planType, int ageInDays, double expectedBalance,
                                            boolean interestApplied) {
        TimeDeposit deposit = new TimeDeposit(1, planType, 1234567.00, OPENED);
        LocalDate asOfDate = OPENED.plusDays(ageInDays);

        calculator.updateBalance(List.of(deposit), asOfDate);

        assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(interestApplied ? asOfDate : null);
    }

    @ParameterizedTest(name = "{0} {1} -> {2}")
    @CsvSource({
            "basic,   1000.00, 1000.83",
            "basic,    100.00,  100.08",
            "basic,      6.00,    6.01",
            "basic,     18.00,   18.01",
            "student, 10000.00, 10025.00",
            "student,    2.00,    2.01",
            "premium, 10000.00, 10041.67"
    })
    @DisplayName("rounds the monthly interest to two decimals, half-up")
    void roundsInterestHalfUp(String planType, double balance, double expectedBalance) {
        TimeDeposit deposit = new TimeDeposit(1, planType, balance, OPENED);

        calculator.updateBalance(List.of(deposit), OPENED.plusDays(100));

        assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
    }

    @Nested
    @DisplayName("edge cases")
    class EdgeCases {

        @Test
        @DisplayName("records the date even when the rounded interest is zero")
        void recordsDateWhenRoundedInterestIsZero() {
            TimeDeposit deposit = new TimeDeposit(1, "basic", 0.50, OPENED);
            LocalDate asOfDate = OPENED.plusDays(31);

            calculator.updateBalance(List.of(deposit), asOfDate);

            assertThat(deposit.getBalance()).isEqualTo(0.50);
            assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(asOfDate);
        }

        @Test
        @DisplayName("an as-of date before the opening date earns nothing")
        void asOfDateBeforeOpeningEarnsNothing() {
            TimeDeposit deposit = new TimeDeposit(1, "basic", 1000.00, OPENED);

            calculator.updateBalance(List.of(deposit), OPENED.minusDays(10));

            assertThat(deposit.getBalance()).isEqualTo(1000.00);
            assertThat(deposit.getLastInterestAppliedDate()).isNull();
        }

        @Test
        @DisplayName("each run adds another month, even for the same as-of date")
        void eachRunAddsAnotherMonth() {
            TimeDeposit deposit = new TimeDeposit(1, "premium", 10000.00, OPENED);
            LocalDate asOfDate = OPENED.plusDays(60);

            calculator.updateBalance(List.of(deposit), asOfDate);
            assertThat(deposit.getBalance()).isEqualTo(10041.67);

            calculator.updateBalance(List.of(deposit), asOfDate);
            assertThat(deposit.getBalance()).isEqualTo(10083.51);
        }

        @Test
        @DisplayName("keeps an earlier interest date when the deposit earns nothing")
        void keepsEarlierInterestDateWhenNothingIsEarned() {
            LocalDate earlier = LocalDate.of(2024, 11, 1);
            TimeDeposit deposit = new TimeDeposit(1, "student", 1234567.00, OPENED, earlier);

            calculator.updateBalance(List.of(deposit), OPENED.plusDays(400));

            assertThat(deposit.getBalance()).isEqualTo(1234567.00);
            assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(earlier);
        }

        @Test
        @DisplayName("updates every deposit in the list independently")
        void updatesEveryDeposit() {
            TimeDeposit basic = new TimeDeposit(1, "basic", 1234567.00, OPENED);
            TimeDeposit student = new TimeDeposit(2, "student", 10000.00, OPENED);
            TimeDeposit premium = new TimeDeposit(3, "premium", 10000.00, LocalDate.of(2024, 2, 1));
            LocalDate asOfDate = LocalDate.of(2024, 2, 15);

            calculator.updateBalance(List.of(basic, student, premium), asOfDate);

            assertThat(basic.getBalance()).isEqualTo(1235595.81);
            assertThat(student.getBalance()).isEqualTo(10025.00);
            assertThat(premium.getBalance()).isEqualTo(10000.00);
            assertThat(premium.getLastInterestAppliedDate()).isNull();
        }
    }
}
