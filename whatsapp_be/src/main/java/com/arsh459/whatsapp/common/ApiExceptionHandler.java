package com.arsh459.whatsapp.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler
    public ResponseEntity<ErrorBody> handleApi(ApiException exception) {
        return respond(exception.getStatus(), exception.getMessage());
    }

    @ExceptionHandler
    public ResponseEntity<ErrorBody> handleAuthentication(AuthenticationException exception) {
        return respond(HttpStatus.UNAUTHORIZED, "Unauthorized");
    }

    @ExceptionHandler
    public ResponseEntity<ErrorBody> handleUnknownRoute(NoResourceFoundException exception) {
        return respond(HttpStatus.NOT_FOUND, "This route does not exist.");
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorBody> handleMalformedRequest(Exception exception) {
        return respond(HttpStatus.BAD_REQUEST, "Malformed request");
    }

    @ExceptionHandler
    public ResponseEntity<ErrorBody> handleUnexpected(Exception exception) {
        if (exception instanceof ErrorResponse response) {
            return respond(response.getStatusCode(), response.getBody().getDetail());
        }
        log.error("Unhandled exception", exception);
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error");
    }

    private ResponseEntity<ErrorBody> respond(HttpStatusCode status, String message) {
        return ResponseEntity.status(status).body(ErrorBody.of(status.value(), message));
    }
}
