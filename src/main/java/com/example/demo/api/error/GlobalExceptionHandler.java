package com.example.demo.api.error;

import com.example.demo.domain.exception.CustomerNotFoundException;
import com.example.demo.domain.exception.CustomerNotActiveException;
import com.example.demo.domain.exception.DuplicateDocumentException;
import com.example.demo.domain.exception.InstallmentNotInReceivableException;
import com.example.demo.domain.exception.InvalidCustomerException;
import com.example.demo.domain.exception.InvalidDocumentException;
import com.example.demo.domain.exception.InvalidReceivableException;
import com.example.demo.domain.exception.PaymentExceedsBalanceException;
import com.example.demo.domain.exception.ReceivableNotCancelableException;
import com.example.demo.domain.exception.ReceivableNotFoundException;
import com.example.demo.domain.exception.ReceivableNotReceivableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({
            InvalidDocumentException.class,
            InvalidCustomerException.class,
            InvalidReceivableException.class,
            CustomerNotActiveException.class
    })
    public ResponseEntity<ApiError> handleValidation(RuntimeException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiError> handleMalformedRequest(Exception ex) {
        return build(HttpStatus.BAD_REQUEST, "requisição inválida");
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(CustomerNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ReceivableNotFoundException.class)
    public ResponseEntity<ApiError> handleReceivableNotFound(ReceivableNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(DuplicateDocumentException.class)
    public ResponseEntity<ApiError> handleConflict(DuplicateDocumentException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(ReceivableNotCancelableException.class)
    public ResponseEntity<ApiError> handleReceivableConflict(ReceivableNotCancelableException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler({PaymentExceedsBalanceException.class})
    public ResponseEntity<ApiError> handlePaymentValidation(PaymentExceedsBalanceException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler({ReceivableNotReceivableException.class})
    public ResponseEntity<ApiError> handleReceivableNotReceivable(ReceivableNotReceivableException ex) {
        return build(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(InstallmentNotInReceivableException.class)
    public ResponseEntity<ApiError> handleInstallmentNotInReceivable(InstallmentNotInReceivableException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String message) {
        ApiError body = ApiError.of(status.value(), status.getReasonPhrase(), message);
        return ResponseEntity.status(status).body(body);
    }
}
