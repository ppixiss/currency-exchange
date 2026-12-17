package currencyexchange.service;

import currencyexchange.dao.CurrencyDao;
import currencyexchange.dao.ExchangeRateDao;
import currencyexchange.dto.ExchangeRateDto;
import currencyexchange.entity.Currency;
import currencyexchange.entity.ExchangeRate;
import currencyexchange.exception.BadRequestException;
import currencyexchange.exception.ConflictException;
import currencyexchange.exception.NotFoundException;
import currencyexchange.mapper.ExchangeRateDtoMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ExchangeRateService {
    private static final ExchangeRateService INSTANCE = new ExchangeRateService();
    private final ExchangeRateDao exchangeRateDao = ExchangeRateDao.getInstance();
    private final CurrencyDao currencyDao = CurrencyDao.getInstance();

    public static ExchangeRateService getInstance() {
        return INSTANCE;
    }

    public List<ExchangeRateDto> findAll() {
        List<ExchangeRate> rates = exchangeRateDao.findAll();

        List<ExchangeRateDto> rateDtos = new ArrayList<>();

        for (ExchangeRate rate : rates) {
            rateDtos.add(ExchangeRateDtoMapper.map(rate));
        }
        return rateDtos;
    }

    public ExchangeRateDto findByPairCodes(String baseCurrencyCode, String targetCurrencyCode) {
        ExchangeRate exchangeRate = exchangeRateDao.findByPairCodes(baseCurrencyCode, targetCurrencyCode)
                .orElseThrow(() -> new NotFoundException("Exchange rate not found: " + baseCurrencyCode + targetCurrencyCode));
        return ExchangeRateDtoMapper.map(exchangeRate);
    }

    public ExchangeRateDto add(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        if (isExchangeRateNotUnique(baseCurrencyCode, targetCurrencyCode)) {
            throw new ConflictException("The exchange rate already exists: " + baseCurrencyCode + targetCurrencyCode);
        }

        Currency baseCurrency = currencyDao.findByCode(baseCurrencyCode)
                .orElseThrow(() -> new NotFoundException("Currency not found: " + baseCurrencyCode));
        Currency targetCurrency = currencyDao.findByCode(targetCurrencyCode)
                .orElseThrow(() -> new NotFoundException("Currency not found: " + targetCurrencyCode));

        int baseCurrencyId = baseCurrency.getId();
        int targetCurrencyId = targetCurrency.getId();

        if (baseCurrencyId == targetCurrencyId) {
            throw new BadRequestException("The base currency code must be different from the target currency code."); //todo это вынести в отдельный метод?
        }

        int newRateId = exchangeRateDao.add(baseCurrencyId, targetCurrencyId, rate);

        ExchangeRate exchangeRate = new ExchangeRate(newRateId, baseCurrency, targetCurrency, rate);
        return ExchangeRateDtoMapper.map(exchangeRate);
    }

    private boolean isExchangeRateNotUnique(String baseCurrencyCode, String targetCurrencyCode) {
        Optional<ExchangeRate> exchangeRate = exchangeRateDao.findByPairCodes(baseCurrencyCode, targetCurrencyCode);
        return exchangeRate.isPresent();
    }

    private ExchangeRateService() {
    }
}
