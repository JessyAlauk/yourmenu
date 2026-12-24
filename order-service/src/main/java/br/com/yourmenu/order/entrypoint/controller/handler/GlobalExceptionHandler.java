package br.com.yourmenu.order.entrypoint.controller.handler;

import br.com.yourmenu.order.core.exception.OrderException;
import br.com.yourmenu.order.core.usecase.OccupancyService.TableLinkRequiredException;
import br.com.yourmenu.order.entrypoint.controller.dto.responses.ErrorResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(OrderException.class)
    ResponseEntity<ErrorResponseDTO> orderError(OrderException failure) {
        HttpStatus status = switch (failure.code()) {
            case INVALID_REQUEST -> HttpStatus.BAD_REQUEST;
            case OCCUPANCY_NOT_FOUND, TAB_NOT_FOUND, ORDER_NOT_FOUND, ORDER_ITEM_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case MENU_ITEM_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case AGE_REQUIREMENT_NOT_MET, CUSTOMER_AGE_UNVERIFIED -> HttpStatus.UNPROCESSABLE_CONTENT;
            case INVALID_STATUS_TRANSITION, OCCUPANCY_CLOSED, TABLE_OCCUPIED, PHONE_ACTIVE, ORDERS_PENDING, TOTAL_UNAVAILABLE -> HttpStatus.CONFLICT;
            case KITCHEN_UNAVAILABLE, ORDER_STORE_UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
            case INTERNAL_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
        return error(status, failure.code().name(), failure.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class})
    ResponseEntity<ErrorResponseDTO> invalidRequest() {
        return error(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "The request contains invalid or missing fields");
    }

    @ExceptionHandler({TransientDataAccessException.class, DataAccessResourceFailureException.class,
            CannotCreateTransactionException.class})
    ResponseEntity<ErrorResponseDTO> databaseUnavailable() {
        return error(HttpStatus.SERVICE_UNAVAILABLE, "ORDER_STORE_UNAVAILABLE", "The order store is temporarily unavailable");
    }

    @ExceptionHandler(TableLinkRequiredException.class)
    ResponseEntity<ErrorResponseDTO> tableLinkRequired() {
        return error(HttpStatus.CONFLICT, "TABLE_LINK_REQUIRED",
                "Link an open tab via PUT /admin/tables/{number}/tabs/{tabNumber} to start the occupancy");
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ErrorResponseDTO> responseStatus(ResponseStatusException failure) {
        return switch (failure.getStatusCode().value()) {
            case 400 -> invalidRequest();
            case 404 -> error(HttpStatus.NOT_FOUND, "NOT_FOUND", "The requested resource was not found");
            case 409 -> error(HttpStatus.CONFLICT, "CONFLICT", "The request conflicts with the current state");
            default -> internalError(failure);
        };
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorResponseDTO> internalError(Exception failure) {
        LOGGER.error("Unexpected order service error ({})", failure.getClass().getSimpleName());
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "An unexpected error occurred");
    }

    private ResponseEntity<ErrorResponseDTO> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(new ErrorResponseDTO(code, message));
    }
}
