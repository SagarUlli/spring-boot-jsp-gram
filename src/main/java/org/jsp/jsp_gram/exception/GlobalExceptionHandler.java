package org.jsp.jsp_gram.exception;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.jsp.jsp_gram.dto.ApiResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AuthException.class)
    public ApiResponse<Void> handleAuth(AuthException ex) {

        return new ApiResponse<>(
                false,
                ex.getMessage()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<Void> handleValidation(MethodArgumentNotValidException ex) {

        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage()).findFirst().orElse("Invalid request");

        return new ApiResponse<>(false, message);
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception ex) {

        ex.printStackTrace();

        return new ApiResponse<>(
                false,
                "Something went wrong."
		);
	}
}