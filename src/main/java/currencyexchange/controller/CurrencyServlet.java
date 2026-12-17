package currencyexchange.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import currencyexchange.dto.CurrencyDto;
import currencyexchange.exception.BadRequestException;
import currencyexchange.service.CurrencyService;
import currencyexchange.validation.InputValidator;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/currency/*")
public class CurrencyServlet extends HttpServlet {
    CurrencyService currencyService = CurrencyService.getInstance();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final int PATH_PREFIX_LENGTH = 1;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String pathInfo = request.getPathInfo();

        if (pathInfo == null) {
            throw new BadRequestException("Currency code is missing from the URL.");
        }

        String code = pathInfo.substring(PATH_PREFIX_LENGTH);

        InputValidator.validateCode(code);

        code = code.toUpperCase(); //todo нужно ли выносить в отдельный класс и методы такие привидения к базовому формату?

        CurrencyDto currencyDto = currencyService.findByCode(code);
        objectMapper.writeValue(response.getWriter(), currencyDto);
    }
}
