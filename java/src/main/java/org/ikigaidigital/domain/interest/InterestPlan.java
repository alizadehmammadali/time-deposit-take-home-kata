package org.ikigaidigital.domain.interest;

/**
 * Interest rule for one time deposit plan type.
 * New plans, or richer rules for existing ones, are added by implementing this interface
 * and registering the implementation in {@link InterestPlans}.
 */
public interface InterestPlan {

    /** The {@code planType} value this rule applies to. */
    String planType();

    /**
     * Interest earned for one month, before rounding.
     *
     * @param balance   current balance of the deposit
     * @param ageInDays whole days between the opening date and the as-of date
     * @return the unrounded interest, or {@code 0} when the deposit is not eligible
     */
    double monthlyInterest(double balance, long ageInDays);
}
