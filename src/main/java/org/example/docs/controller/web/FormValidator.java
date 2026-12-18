package org.example.docs.controller.web;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.Set;

@Component
public class FormValidator {

    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("organizationName", "Организация"),
            Map.entry("employeeFullName", "ФИО сотрудника"),
            Map.entry("position", "Должность"),
            Map.entry("certificateNumber", "Номер справки"),
            Map.entry("employmentDate", "Дата приёма"),
            Map.entry("salary", "Зарплата"),
            Map.entry("sickLeaveFrom", "Больничный с"),
            Map.entry("sickLeaveTo", "Больничный по"),
            Map.entry("vacationFrom", "Отпуск с"),
            Map.entry("vacationTo", "Отпуск по"),
            Map.entry("resignationDate", "Дата увольнения"),
            Map.entry("issueDate", "Дата выдачи"),
            Map.entry("applicationDate", "Дата заявления"),
            Map.entry("directorName", "Руководитель"),
            Map.entry("sickLeavePeriodValid", "Период больничного"),
            Map.entry("vacationPeriodValid", "Период отпуска"),
            Map.entry("applicationDateValid", "Дата заявления"),
            Map.entry("resignationDateValid", "Дата увольнения"),
            Map.entry("issueDateValid", "Дата выдачи")
    );

    private final Validator validator;

    public FormValidator(Validator validator) {
        this.validator = validator;
    }

    public LocalDate date(Map<String, String> params, String field, String label,
                          Map<String, String> errors) {
        String value = params.get(field);
        if (value == null || value.isBlank()) {
            errors.put(field, label + ": укажите дату");
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            errors.put(field, label + ": неверная дата");
            return null;
        }
    }

    public BigDecimal money(Map<String, String> params, Map<String, String> errors) {
        String value = params.get("salary");
        if (value == null || value.isBlank()) {
            errors.put("salary", "Зарплата: укажите сумму");
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            errors.put("salary", "Зарплата: неверная сумма");
            return null;
        }
    }

    public <T> void validate(T request, Map<String, String> errors) {
        Set<ConstraintViolation<T>> violations = validator.validate(request);
        for (ConstraintViolation<T> violation : violations) {
            String path = violation.getPropertyPath().toString();
            String field = path.substring(path.lastIndexOf('.') + 1);
            String label = LABELS.get(field);
            errors.putIfAbsent(field,
                    (label == null ? field : label) + ": " + violation.getMessage());
        }
    }
}
