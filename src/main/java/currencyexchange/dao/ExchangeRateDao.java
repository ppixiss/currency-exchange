package currencyexchange.dao;

import currencyexchange.entity.Currency;
import currencyexchange.entity.ExchangeRate;
import currencyexchange.exception.DaoException;
import currencyexchange.util.ConnectionManager;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ExchangeRateDao {
    private static final ExchangeRateDao INSTANCE = new ExchangeRateDao();
    private static final String FIND_ALL_SQL = """
            SELECT
                er.id,
                er.rate,
                base.id AS base_id,
                base.code AS base_code,
                base.full_name AS base_full_name,
                base.sign AS base_sign,
                target.id AS target_id,
                target.code AS target_code,
                target.full_name AS target_full_name,
                target.sign AS target_sign
             FROM exchange_rates er
             JOIN currencies base on er.base_currency_id = base.id
             JOIN currencies target on er.target_currency_id = target.id
            """;
    private static final String FIND_BY_CURRENCY_CODES = FIND_ALL_SQL + """
             WHERE base_code = ?
            AND target_code = ?
            """;
    private static final String ADD_NEW_RATE_SQL = """
            INSERT INTO exchange_rates (base_currency_id, target_currency_id, rate)
            VALUES (?, ?, ?)
            """;

    public static ExchangeRateDao getInstance() {
        return INSTANCE;
    }

    public List<ExchangeRate> findAll() {
        try (var connection = ConnectionManager.open();
             var pStatement = connection.prepareStatement(FIND_ALL_SQL);
             var resultSet = pStatement.executeQuery()) {

            List<ExchangeRate> rates = new ArrayList<>();

            while (resultSet.next()) {
                rates.add(createExchangeRate(resultSet));
            }
            return rates;
        } catch (SQLException e) {
            throw new DaoException(e);
        }
    }

    public Optional<ExchangeRate> findByPairCodes(String baseCurrencyCode, String targetCurrencyCode) {
        try (var connection = ConnectionManager.open();
             var pStatement = connection.prepareStatement(FIND_BY_CURRENCY_CODES)) {

            pStatement.setString(1, baseCurrencyCode);
            pStatement.setString(2, targetCurrencyCode);

            var resultSet = pStatement.executeQuery();

            ExchangeRate exchangeRate = null;

            if (resultSet.next()) {
                exchangeRate = createExchangeRate(resultSet);
            }
            return Optional.ofNullable(exchangeRate);
        } catch (SQLException e) {
            throw new DaoException(e);
        }
    }

    public int add(int baseCurrencyId, int targetCurrencyId, BigDecimal rate) {
        try (var connection = ConnectionManager.open();
             var pStatement = connection.prepareStatement(ADD_NEW_RATE_SQL, Statement.RETURN_GENERATED_KEYS)) {

            pStatement.setInt(1, baseCurrencyId);
            pStatement.setInt(2, targetCurrencyId);
            pStatement.setBigDecimal(3, rate);

            pStatement.executeUpdate();
            var key = pStatement.getGeneratedKeys();

            ExchangeRate exchangeRate = null;

            if (!key.next()) {
                throw new DaoException("Failed to retrieve generated key");
            }

            return key.getInt(1);

        } catch (SQLException e) {
            throw new DaoException(e);
        }
    }

    private ExchangeRateDao() {
    }

    private ExchangeRate createExchangeRate(ResultSet resultSet) throws SQLException {
        var baseCurrency = new Currency(
                resultSet.getInt("base_id"),
                resultSet.getString("base_code"),
                resultSet.getString("base_full_name"),
                resultSet.getString("base_sign"));

        var targetCurrency = new Currency(
                resultSet.getInt("target_id"),
                resultSet.getString("target_code"),
                resultSet.getString("target_full_name"),
                resultSet.getString("target_sign"));

        return new ExchangeRate(resultSet.getInt("id"),
                baseCurrency,
                targetCurrency,
                resultSet.getBigDecimal("rate"));
    }  //todo подумать над названием? Тут будто не про Entity
}
