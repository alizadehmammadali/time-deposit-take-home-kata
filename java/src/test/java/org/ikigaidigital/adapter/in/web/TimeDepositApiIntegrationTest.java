package org.ikigaidigital.adapter.in.web;

import org.ikigaidigital.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end tests through the REST API against PostgreSQL in Testcontainers.
 * Data: four deposits opened on 2024-01-01 (basic 1234567.00, student 10000.00, premium 10000.00,
 * unknown plan "gold" 500.00), see {@code sql/time-deposits.sql}. Expected balances are literals.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, TimeDepositApiIntegrationTest.FixedClock.class})
@Sql("/sql/time-deposits.sql")
class TimeDepositApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void retrievesAllDepositsWithTheirWithdrawals() throws Exception {
        mockMvc.perform(get("/time-deposits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].planType").value("basic"))
                .andExpect(jsonPath("$[0].balance").value(1234567.00))
                .andExpect(jsonPath("$[0].openedDate").value("2024-01-01"))
                .andExpect(jsonPath("$[0].lastInterestAppliedDate").value(nullValue()))
                .andExpect(jsonPath("$[0].withdrawals[*].id", contains(2, 1)))
                .andExpect(jsonPath("$[0].withdrawals[0].amount").value(250.50))
                .andExpect(jsonPath("$[0].withdrawals[0].date").value("2024-01-10"))
                .andExpect(jsonPath("$[1].withdrawals", empty()))
                .andExpect(jsonPath("$[2].withdrawals[*].id", contains(3)))
                .andExpect(jsonPath("$[3].lastInterestAppliedDate").value("2023-12-01"));
    }

    @Test
    void updatesBalancesForTheGivenDateAndPersistsThem() throws Exception {
        mockMvc.perform(post("/time-deposits/balance-updates").param("asOfDate", "2024-02-16"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].balance", contains(1235595.81, 10025.00, 10041.67, 500.00)))
                .andExpect(jsonPath("$[*].lastInterestAppliedDate",
                        contains("2024-02-16", "2024-02-16", "2024-02-16", "2023-12-01")))
                .andExpect(jsonPath("$[0].withdrawals[*].id", contains(2, 1)));

        mockMvc.perform(get("/time-deposits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].balance", contains(1235595.81, 10025.00, 10041.67, 500.00)));
    }

    @Test
    void eachCallIsAnotherInterestRun() throws Exception {
        mockMvc.perform(post("/time-deposits/balance-updates").param("asOfDate", "2024-02-16"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/time-deposits/balance-updates").param("asOfDate", "2024-02-16"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].balance", contains(1236625.47, 10050.06, 10083.51, 500.00)));
    }

    @Test
    void defaultsToTodayWhenNoDateIsGiven() throws Exception {
        // The fixed clock says today is 2024-02-01: deposits are 31 days old, too young for premium.
        mockMvc.perform(post("/time-deposits/balance-updates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].balance", contains(1235595.81, 10025.00, 10000.00, 500.00)))
                .andExpect(jsonPath("$[*].lastInterestAppliedDate",
                        contains("2024-02-01", "2024-02-01", null, "2023-12-01")));
    }

    @Test
    void rejectsAnInvalidDate() throws Exception {
        mockMvc.perform(post("/time-deposits/balance-updates").param("asOfDate", "16-02-2024"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Bad Request"));
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class FixedClock {

        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2024-02-01T10:00:00Z"), ZoneOffset.UTC);
        }
    }
}
