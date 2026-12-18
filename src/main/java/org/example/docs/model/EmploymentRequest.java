package org.example.docs.model;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmploymentRequest(

        @NotBlank
        @Size(max = 200)
        String organizationName,

        @NotBlank
        @Size(max = 120)
        String employeeFullName,

        @NotBlank
        @Size(max = 120)
        String position,

        @NotNull
        @PastOrPresent
        LocalDate employmentDate,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 10, fraction = 2)
        BigDecimal salary,

        @NotNull
        @PastOrPresent
        LocalDate issueDate,

        @NotBlank
        @Size(max = 200)
        String directorName
) {

    @AssertTrue(message = "Дата выдачи не может быть раньше даты приёма")
    public boolean isIssueDateValid() {
        return issueDate == null
                || employmentDate == null
                || !issueDate.isBefore(employmentDate);
    }
}
