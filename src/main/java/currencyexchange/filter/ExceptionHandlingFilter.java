package currencyexchange.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import currencyexchange.dto.ErrorResponseDto;
import currencyexchange.exception.BadRequestException;
import currencyexchange.exception.ConflictException;
import currencyexchange.exception.DaoException;
import currencyexchange.exception.NotFoundException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebFilter("/*")
public class ExceptionHandlingFilter extends HttpFilter {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        try {
            chain.doFilter(request, response);
        } catch (BadRequestException e) {
            writeErrorResponse(HttpServletResponse.SC_BAD_REQUEST, e.getMessage(), response);
        } catch (NotFoundException e) {
            writeErrorResponse(HttpServletResponse.SC_NOT_FOUND, e.getMessage(), response);
        } catch (ConflictException e) {
            writeErrorResponse(HttpServletResponse.SC_CONFLICT, e.getMessage(), response);
        } catch (DaoException e) {
            writeErrorResponse(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage(), response);
        }
    }

    private void writeErrorResponse(int httpStatus, String message, HttpServletResponse response) throws IOException {
        response.setStatus(httpStatus);
        response.setContentType("application/json;charset=UTF-8");
        ErrorResponseDto responseDto = new ErrorResponseDto(message);
        objectMapper.writeValue(response.getWriter(), responseDto);
    }
}
