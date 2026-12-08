package org.ikigaidigital.domain.interest;

/**
 * A plan that pays a fixed annual rate, one twelfth per monthly run, while the deposit is eligible.
 */
public abstract class AnnualRatePlan implements InterestPlan {

    private static final int MONTHS_PER_YEAR = 12;

    private final String planType;
    private final double annualRate;

    protected AnnualRatePlan(String planType, double annualRate) {
        this.planType = planType;
        this.annualRate = annualRate;
    }

    @Override
    public final String planType() {
        return planType;
    }

    @Override
    public final double monthlyInterest(double balance, long ageInDays) {
        if (!isEligible(ageInDays)) {
            return 0;
        }
        // Same evaluation order as the original code (balance * rate / 12),
        // so floating-point results are identical.
        return balance * annualRate / MONTHS_PER_YEAR;
    }

    /** Whether a deposit of the given age earns interest under this plan. */
    protected abstract boolean isEligible(long ageInDays);
}
