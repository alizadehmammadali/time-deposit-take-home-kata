package org.ikigaidigital.adapter.out.persistence;

import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.TimeDeposit;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
class JdbcTimeDepositRepository implements TimeDepositRepository {

    private static final String SELECT_ALL = """
            SELECT id, "planType", balance, "openedDate", "lastInterestAppliedDate"
            FROM "timeDeposits"
            ORDER BY id
            """;

    private static final String UPDATE_BALANCE = """
            UPDATE "timeDeposits"
            SET balance = :balance, "lastInterestAppliedDate" = :lastInterestAppliedDate
            WHERE id = :id
            """;

    private static final int BALANCE_SCALE = 2;

    private final NamedParameterJdbcTemplate jdbc;

    JdbcTimeDepositRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<TimeDeposit> findAll() {
        return jdbc.query(SELECT_ALL, Map.of(), this::toTimeDeposit);
    }

    @Override
    public List<TimeDeposit> findAllForUpdate() {
        return jdbc.query(SELECT_ALL + " FOR UPDATE", Map.of(), this::toTimeDeposit);
    }

    @Override
    public void saveAll(List<TimeDeposit> deposits) {
        SqlParameterSource[] batch = deposits.stream()
                .map(JdbcTimeDepositRepository::toUpdateParameters)
                .toArray(SqlParameterSource[]::new);
        jdbc.batchUpdate(UPDATE_BALANCE, batch);
    }

    private TimeDeposit toTimeDeposit(ResultSet rs, int rowNum) throws SQLException {
        return new TimeDeposit(
                rs.getInt("id"),
                rs.getString("planType"),
                rs.getBigDecimal("balance").doubleValue(),
                rs.getObject("openedDate", LocalDate.class),
                rs.getObject("lastInterestAppliedDate", LocalDate.class));
    }

    private static SqlParameterSource toUpdateParameters(TimeDeposit deposit) {
        return new MapSqlParameterSource()
                .addValue("id", deposit.getId())
                .addValue("balance", toMoney(deposit.getBalance()))
                .addValue("lastInterestAppliedDate", deposit.getLastInterestAppliedDate());
    }

    /** The calculator works in doubles; the table stores money with two decimals. */
    private static BigDecimal toMoney(double amount) {
        return BigDecimal.valueOf(amount).setScale(BALANCE_SCALE, RoundingMode.HALF_UP);
    }
}
