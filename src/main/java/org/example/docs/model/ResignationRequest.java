package org.example.docs.model;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ResignationRequest(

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
        LocalDate resignationDate,

        @NotNull
        @PastOrPresent
        LocalDate applicationDate,

        @NotBlank
        @Size(max = 200)
        String directorName
) {

    @AssertTrue(message = "Дата увольнения не может быть раньше даты заявления")
    public boolean isResignationDateValid() {
        return resignationDate == null
                || applicationDate == null
                || !resignationDate.isBefore(applicationDate);
    }
}
