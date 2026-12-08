package org.ikigaidigital.adapter.out.persistence;

import org.ikigaidigital.application.port.out.WithdrawalRepository;
import org.ikigaidigital.domain.Withdrawal;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
class JdbcWithdrawalRepository implements WithdrawalRepository {

    private static final String SELECT_ALL = """
            SELECT id, "timeDepositId", amount, "date"
            FROM withdrawals
            ORDER BY "timeDepositId", "date", id
            """;

    private final NamedParameterJdbcTemplate jdbc;

    JdbcWithdrawalRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Withdrawal> findAll() {
        return jdbc.query(SELECT_ALL, Map.of(), this::toWithdrawal);
    }

    private Withdrawal toWithdrawal(ResultSet rs, int rowNum) throws SQLException {
        return new Withdrawal(
                rs.getInt("id"),
                rs.getInt("timeDepositId"),
                rs.getBigDecimal("amount"),
                rs.getObject("date", LocalDate.class));
    }
}
