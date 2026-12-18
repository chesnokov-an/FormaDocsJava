package org.example.docs.model;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record SickLeaveRequest(

        @NotBlank
        @Size(max = 200)
        String organizationName,

        @NotBlank
        @Size(max = 120)
        String employeeFullName,

        @NotBlank
        @Size(max = 120)
        String position,

        @NotBlank
        @Size(max = 50)
        String certificateNumber,

        @NotNull
        LocalDate sickLeaveFrom,

        @NotNull
        LocalDate sickLeaveTo,

        @NotNull
        @PastOrPresent
        LocalDate issueDate,

        @NotBlank
        @Size(max = 200)
        String directorName
) {

    @AssertTrue(message = "Дата окончания больничного не может быть раньше даты начала")
    public boolean isSickLeavePeriodValid() {
        return sickLeaveFrom == null
                || sickLeaveTo == null
                || !sickLeaveTo.isBefore(sickLeaveFrom);
    }

    @AssertTrue(message = "Дата выдачи не может быть раньше начала больничного")
    public boolean isIssueDateValid() {
        return issueDate == null
                || sickLeaveFrom == null
                || !issueDate.isBefore(sickLeaveFrom);
    }
}
