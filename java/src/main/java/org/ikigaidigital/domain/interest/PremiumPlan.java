package org.ikigaidigital.domain.interest;

/** 5% a year once the deposit is older than 45 days. */
public final class PremiumPlan extends AnnualRatePlan {

    private static final String PLAN_TYPE = "premium";

    private static final long MIN_AGE_EXCLUSIVE = 45;

    public PremiumPlan() {
        super(PLAN_TYPE, 0.05);
    }

    @Override
    protected boolean isEligible(long ageInDays) {
        return ageInDays > MIN_AGE_EXCLUSIVE;
    }
}
