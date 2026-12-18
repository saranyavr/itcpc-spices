package com.itcpc.spices.payment.controller;

import com.itcpc.spices.common.dto.ApiResponse;
import com.itcpc.spices.payment.service.PaymentException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Lives inside the payment module so the common module does not depend on payment internals.
 * Highest precedence, otherwise the catch-all handler in GlobalExceptionHandler turns everything into 500.
 */
@RestControllerAdvice(basePackageClasses = PaymentController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class PaymentExceptionHandler {

    @ExceptionHandler(PaymentException.class)
    public ResponseEntity<ApiResponse<Void>> handle(PaymentException ex) {
        return ResponseEntity.status(ex.getStatus()).body(ApiResponse.error(ex.getMessage()));
    }
}
