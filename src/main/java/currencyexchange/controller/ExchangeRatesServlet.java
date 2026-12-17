package currencyexchange.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import currencyexchange.dto.ExchangeRateDto;
import currencyexchange.exception.BadRequestException;
import currencyexchange.service.ExchangeRateService;
import currencyexchange.validation.InputValidator;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends HttpServlet {
    private final ExchangeRateService exchangeRateService = ExchangeRateService.getInstance();
    private final ObjectMapper objectMapper = new ObjectMapper();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<ExchangeRateDto> ratesDtos = exchangeRateService.findAll();

        objectMapper.writeValue(response.getWriter(), ratesDtos);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String baseCurrencyCode = request.getParameter("baseCurrencyCode");
        String targetCurrencyCode = request.getParameter("targetCurrencyCode");
        String parameter = request.getParameter("rate");

        if (baseCurrencyCode == null || targetCurrencyCode == null || parameter == null) {
            throw new BadRequestException("The required field is missing.");
        }

        baseCurrencyCode = baseCurrencyCode.trim().toUpperCase();
        targetCurrencyCode = targetCurrencyCode.trim().toUpperCase();
        parameter = parameter.replace(',','.');

        InputValidator.validateCode(baseCurrencyCode);
        InputValidator.validateCode(targetCurrencyCode);
        InputValidator.validateRate(parameter);

        BigDecimal rate = new BigDecimal(parameter);

        ExchangeRateDto exchangeRateDto = exchangeRateService.add(baseCurrencyCode, targetCurrencyCode, rate);
        objectMapper.writeValue(response.getWriter(), exchangeRateDto);
    }
}
