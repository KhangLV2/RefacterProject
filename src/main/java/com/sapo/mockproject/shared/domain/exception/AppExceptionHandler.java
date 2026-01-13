package com.sapo.mockproject.shared.domain.exception;

import com.sapo.mockproject.shared.domain.entity.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class AppExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<BaseResponse<Integer>> handlerAppException(AppException appException) {
        ExceptionVariable exceptionVariable = appException.getExceptionVariable();
        log.error("AppException: {}", exceptionVariable.getMessage());
        return ResponseEntity.status(exceptionVariable.getStatus())
                .body(BaseResponse.<Integer>builder()
                        .data(exceptionVariable.getCode())
                        .message(exceptionVariable.getMessage()).build());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse<Map<String, String>>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach((error) -> {
            String fieldName = error.getField();
            errors.put(fieldName, error.getDefaultMessage());
        });
        log.error("Validation errors: {}", errors);
        BaseResponse<Map<String, String>> baseResponse = BaseResponse.<Map<String, String>>builder()
                .message(errors.values().iterator().next())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(baseResponse);
    }

    @ExceptionHandler({RuntimeException.class, Exception.class})
    public ResponseEntity<BaseResponse<Void>> handleException(Exception ex) {
        log.error("Exception: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(BaseResponse.<Void>builder()
                        .message("An unexpected error occurred")
                        .build());
    }

}
