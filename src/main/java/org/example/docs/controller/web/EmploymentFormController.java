package org.example.docs.controller.web;

import jakarta.servlet.http.HttpServletResponse;
import org.example.docs.model.EmploymentRequest;
import org.example.docs.service.EmploymentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class EmploymentFormController {

    private final EmploymentService employmentService;
    private final FormValidator formValidator;
    private final FormSupport support;

    public EmploymentFormController(EmploymentService employmentService,
                                    FormValidator formValidator,
                                    FormSupport support) {
        this.employmentService = employmentService;
        this.formValidator = formValidator;
        this.support = support;
    }

    @PostMapping("/forms/employment")
    public String create(@RequestParam Map<String, String> params,
                         Model model,
                         HttpServletResponse response) {
        Map<String, String> errors = new LinkedHashMap<>();

        LocalDate employmentDate = formValidator.date(params, "employmentDate", "Дата приёма", errors);
        BigDecimal salary = formValidator.money(params, errors);
        LocalDate issueDate = formValidator.date(params, "issueDate", "Дата выдачи", errors);

        EmploymentRequest request = new EmploymentRequest(
                params.get("organizationName"),
                params.get("employeeFullName"),
                params.get("position"),
                employmentDate,
                salary,
                issueDate,
                params.get("directorName")
        );

        return support.submit(request, params, errors, model, response, "employment",
                output -> employmentService.render(request, output), "employment.pdf");
    }
}
