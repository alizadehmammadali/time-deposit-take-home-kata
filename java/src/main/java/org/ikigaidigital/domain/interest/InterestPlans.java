package org.ikigaidigital.domain.interest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Registry of the interest plans the bank offers, looked up by {@code planType}.
 */
public final class InterestPlans {

    private final Map<String, InterestPlan> plansByType = new HashMap<>();

    private InterestPlans(List<InterestPlan> plans) {
        for (InterestPlan plan : plans) {
            if (plansByType.putIfAbsent(plan.planType(), plan) != null) {
                throw new IllegalArgumentException("Duplicate interest plan: " + plan.planType());
            }
        }
    }

    public static InterestPlans of(List<InterestPlan> plans) {
        return new InterestPlans(plans);
    }

    /** The plans currently in production: basic, student and premium. */
    public static InterestPlans standard() {
        return of(List.of(new BasicPlan(), new StudentPlan(), new PremiumPlan()));
    }

    /** The plan for a plan type, or empty for an unknown type (which earns nothing). */
    public Optional<InterestPlan> find(String planType) {
        return Optional.ofNullable(plansByType.get(planType));
    }
}
