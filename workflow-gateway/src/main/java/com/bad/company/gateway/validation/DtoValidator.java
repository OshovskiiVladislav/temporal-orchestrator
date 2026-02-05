package com.bad.company.gateway.validation;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ValidationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DtoValidator {

    private final Validator validator;

    private static final String COLON = ": ";
    private static final String SEMICOLON = "; ";

    public void validate(Object dto, Class<?>... groups) {
        Set<? extends ConstraintViolation<?>> violations = validator.validate(dto, groups);

        handleViolations(violations)
                .ifPresent(msg -> {
                    throw new ValidationException(msg);
                });
    }

    private Optional<String> handleViolations(Set<? extends ConstraintViolation<?>> violations) {
        List<String> errors = new ArrayList<>();
        for (ConstraintViolation<?> violation : violations) {
            var fieldError = violation.getPropertyPath().toString() + COLON + violation.getMessage();
            errors.add(fieldError);
        }

        if (!errors.isEmpty()) {
            return Optional.of(String.join(SEMICOLON, errors));
        }
        return Optional.empty();
    }

}
