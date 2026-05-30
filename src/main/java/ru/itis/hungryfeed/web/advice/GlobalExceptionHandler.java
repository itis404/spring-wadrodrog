package ru.itis.hungryfeed.web.advice;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import ru.itis.hungryfeed.web.model.ApiError;
import ru.itis.hungryfeed.web.model.ValidationError;

import javax.naming.AuthenticationException;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @Value("${spring.application.name}")
    private String appName;

    @ExceptionHandler(Exception.class)
    public Object handleAll(Exception ex, HttpServletRequest request) {
        return isApiRequest(request) ? buildApiError(ex) : buildHtmlError(ex);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public Object handleResponseStatus(ResponseStatusException ex, HttpServletRequest request) {
        if (isApiRequest(request)) {
            ApiError error = new ApiError().message(ex.getReason());
            return ResponseEntity.status(ex.getStatusCode()).body(error);
        }
        return buildHtmlError(ex);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        if (isApiRequest(request)) {
            Map<String, String> errors = new HashMap<>();
            for (FieldError error : ex.getBindingResult().getFieldErrors()) {
                errors.put(error.getField(), error.getDefaultMessage());
            }
            ValidationError error = new ValidationError()
                    .message("Invalid request")
                    .errors(errors);
            return ResponseEntity.badRequest().body(error);
        }
        return buildHtmlError(ex);
    }

    private ResponseEntity<Object> buildApiError(Exception ex) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String message = "Internal server error";

        switch (ex) {
            case ResponseStatusException rse -> {
                status = HttpStatus.valueOf(rse.getStatusCode().value());
                message = rse.getReason();
            }
            case HttpMessageNotReadableException _ -> {
                status = HttpStatus.BAD_REQUEST;
                message = "Invalid request body";
            }
            case MethodArgumentTypeMismatchException _ -> {
                status = HttpStatus.BAD_REQUEST;
                message = "Argument type mismatch";
            }
            case AuthenticationException _ -> {
                status = HttpStatus.UNAUTHORIZED;
                message = "Authentication failed";
            }
            case NoResourceFoundException _ -> {
                status = HttpStatus.NOT_FOUND;
                message = "Resource not found";
            }
            case HttpRequestMethodNotSupportedException e -> {
                status = HttpStatus.METHOD_NOT_ALLOWED;
                message = e.getMessage();
            }
            case NoSuchElementException _ -> {
                status = HttpStatus.NOT_FOUND;
                message = "Object not found";
            }
            default -> log.error("API error: {}", ex.getMessage(), ex);
        }

        return ResponseEntity.status(status).body(new ApiError().message(message));
    }

    private Object buildHtmlError(Exception ex) {
        ModelAndView mav = new ModelAndView("error");
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String title = "Серверная ошибка";
        String message = "Что-то сломалось на нашей стороне. Сожалеем об этом :(";

        if (ex instanceof NoResourceFoundException) {
            status = HttpStatus.NOT_FOUND;
            title = "Не найдено";
            message = "Страницы по этому адресу не существует";
        }

        mav.addObject("appName", appName);
        mav.addObject("title", title);
        mav.addObject("message", message);
        mav.setStatus(status);

        if (status == HttpStatus.INTERNAL_SERVER_ERROR) {
            log.error("{}: {}", status.getReasonPhrase(), ex.getMessage(), ex);
        }

        return mav;
    }

    private boolean isApiRequest(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/api/");
    }
}
