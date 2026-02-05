package com.bad.company.gateway.monitoring;

import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import com.bad.company.gateway.dto.ErrorDto;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class HttpErrorService {

    private static final String FIELD_ERROR_SEPARATOR = ": ";
    private static final String ERROR_SEPARATOR = "; ";
    
    public ErrorDto prepareError(Throwable e) {
        String traceId = HttpContext.getRequestIdSafe();
        String message = LogUtils.toHttpLog(e.getMessage());
        log.error(message, e);
        return buildErrorDto(e, traceId);
    }

    public ErrorDto prepareValidationError(MethodArgumentNotValidException ex) {
        String message = buildValidationErrorMessage(ex);
        return prepareError(new ValidationException(message));
    }

    private String buildValidationErrorMessage(MethodArgumentNotValidException ex) {
        StringBuilder errors = new StringBuilder();

        appendFieldErrors(ex.getFieldErrors(), errors, !ex.getGlobalErrors().isEmpty());
        appendGlobalErrors(ex.getGlobalErrors(), errors);

        return errors.toString();
    }

    private void appendFieldErrors(List<FieldError> fieldErrors, StringBuilder errors, boolean hasGlobalErrors) {
        for (int i = 0; i < fieldErrors.size(); i++) {
            FieldError error = fieldErrors.get(i);
            errors.append(error.getField())
                    .append(FIELD_ERROR_SEPARATOR)
                    .append(error.getDefaultMessage());

            if (i < fieldErrors.size() - 1 || hasGlobalErrors) {
                errors.append(ERROR_SEPARATOR);
            }
        }
    }

    private void appendGlobalErrors(List<ObjectError> globalErrors, StringBuilder errors) {
        for (int i = 0; i < globalErrors.size(); i++) {
            ObjectError error = globalErrors.get(i);
            errors.append(error.getObjectName())
                    .append(FIELD_ERROR_SEPARATOR)
                    .append(error.getDefaultMessage());

            if (i < globalErrors.size() - 1) {
                errors.append(ERROR_SEPARATOR);
            }
        }
    }

    private static ErrorDto buildErrorDto(Throwable e, String traceId) {
        return new ErrorDto(traceId, e.getClass().getSimpleName(), e.getMessage());
    }

}
