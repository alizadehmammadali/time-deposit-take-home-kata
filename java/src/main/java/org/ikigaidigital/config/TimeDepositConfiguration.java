package org.ikigaidigital.config;

import org.ikigaidigital.domain.TimeDepositCalculator;
import org.ikigaidigital.domain.interest.InterestPlans;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class TimeDepositConfiguration {

    @Bean
    public TimeDepositCalculator timeDepositCalculator() {
        return new TimeDepositCalculator(InterestPlans.standard());
    }

    /** Clock that decides what "today" is for the balance update endpoint. */
    @Bean
    public Clock clock(@Value("${time-deposits.zone-id:UTC}") ZoneId zoneId) {
        return Clock.system(zoneId);
    }
}
