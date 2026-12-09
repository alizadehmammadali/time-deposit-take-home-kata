package org.ikigaidigital.domain.interest;

/** 1% a year once the deposit is older than 30 days. */
public final class BasicPlan extends AnnualRatePlan {

    private static final String PLAN_TYPE = "basic";

    private static final long MIN_AGE_EXCLUSIVE = 30;

    public BasicPlan() {
        super(PLAN_TYPE, 0.01);
    }

    @Override
    protected boolean isEligible(long ageInDays) {
        return ageInDays > MIN_AGE_EXCLUSIVE;
    }
}
