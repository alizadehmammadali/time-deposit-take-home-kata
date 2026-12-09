package org.ikigaidigital.domain.interest;

/** 3% a year while the deposit is older than 30 days and younger than 366 days. */
public final class StudentPlan extends AnnualRatePlan {

    private static final String PLAN_TYPE = "student";

    private static final long MIN_AGE_EXCLUSIVE = 30;
    private static final long MAX_AGE_EXCLUSIVE = 366;

    public StudentPlan() {
        super(PLAN_TYPE, 0.03);
    }

    @Override
    protected boolean isEligible(long ageInDays) {
        return ageInDays > MIN_AGE_EXCLUSIVE && ageInDays < MAX_AGE_EXCLUSIVE;
    }
}
