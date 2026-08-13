package com.example.demo.api.error;

import com.example.demo.domain.exception.CustomerNotActiveException;
import com.example.demo.domain.exception.CustomerNotFoundException;
import com.example.demo.domain.exception.DuplicateDocumentException;
import com.example.demo.domain.exception.InstallmentNotInReceivableException;
import com.example.demo.domain.exception.InvalidCustomerException;
import com.example.demo.domain.exception.InvalidDocumentException;
import com.example.demo.domain.exception.InvalidReceivableException;
import com.example.demo.domain.exception.PaymentExceedsBalanceException;
import com.example.demo.domain.exception.ReceivableNotCancelableException;
import com.example.demo.domain.exception.ReceivableNotFoundException;
import com.example.demo.domain.exception.ReceivableNotReceivableException;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.lang.reflect.Method;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldMapValidationErrorsToBadRequest() {
        assertThat(handler.handleValidation(new InvalidDocumentException("invalid")).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(handler.handleValidation(new InvalidCustomerException("invalid")).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(handler.handleValidation(new InvalidReceivableException("invalid")).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(handler.handleValidation(new CustomerNotActiveException(UUID.randomUUID())).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldMapNotFoundErrorsToNotFound() {
        assertThat(handler.handleNotFound(new CustomerNotFoundException(UUID.randomUUID())).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(handler.handleReceivableNotFound(new ReceivableNotFoundException(UUID.randomUUID())).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldMapConflictErrorsToConflict() {
        assertThat(handler.handleConflict(new DuplicateDocumentException("123")).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
        assertThat(handler.handleReceivableConflict(new ReceivableNotCancelableException(UUID.randomUUID())).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
        assertThat(handler.handleReceivableNotReceivable(new ReceivableNotReceivableException(UUID.randomUUID())).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void shouldMapMalformedRequestsToBadRequest() throws Exception {
        ResponseEntity<ApiError> response = handler.handleMalformedRequest(new MissingServletRequestParameterException("dataBase", "String"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("requisição inválida");
    }

    @Test
    void shouldMapTypeMismatchToBadRequest() throws Exception {
        Method method = SampleController.class.getMethod("sample", UUID.class);
        MethodParameter parameter = new MethodParameter(method, 0);
        MethodArgumentTypeMismatchException ex = new MethodArgumentTypeMismatchException(
                "abc",
                UUID.class,
                "clienteId",
                parameter,
                new IllegalArgumentException("bad")
        );

        ResponseEntity<ApiError> response = handler.handleMalformedRequest(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("requisição inválida");
    }

    @Test
    void shouldMapPaymentAndInstallmentErrors() {
        assertThat(handler.handlePaymentValidation(new PaymentExceedsBalanceException(new java.math.BigDecimal("10.00"), new java.math.BigDecimal("5.00"))).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(handler.handleInstallmentNotInReceivable(new InstallmentNotInReceivableException(UUID.randomUUID(), UUID.randomUUID())).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    static class SampleController {
        public void sample(UUID clienteId) {
        }
    }
}
