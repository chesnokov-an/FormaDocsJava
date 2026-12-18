package org.example.docs.model;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record VacationRequest(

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
        LocalDate vacationFrom,

        @NotNull
        LocalDate vacationTo,

        @NotNull
        @PastOrPresent
        LocalDate applicationDate,

        @NotBlank
        @Size(max = 200)
        String directorName
) {

    @AssertTrue(message = "Дата окончания отпуска не может быть раньше даты начала")
    public boolean isVacationPeriodValid() {
        return vacationFrom == null
                || vacationTo == null
                || !vacationTo.isBefore(vacationFrom);
    }

    @AssertTrue(message = "Дата заявления не может быть позже начала отпуска")
    public boolean isApplicationDateValid() {
        return applicationDate == null
                || vacationFrom == null
                || !applicationDate.isAfter(vacationFrom);
    }
}
