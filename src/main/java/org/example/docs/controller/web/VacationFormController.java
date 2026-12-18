package org.example.docs.controller.web;

import jakarta.servlet.http.HttpServletResponse;
import org.example.docs.model.VacationRequest;
import org.example.docs.service.VacationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class VacationFormController {

    private final VacationService vacationService;
    private final FormValidator formValidator;
    private final FormSupport support;

    public VacationFormController(VacationService vacationService,
                                  FormValidator formValidator,
                                  FormSupport support) {
        this.vacationService = vacationService;
        this.formValidator = formValidator;
        this.support = support;
    }

    @PostMapping("/forms/vacation")
    public String create(@RequestParam Map<String, String> params,
                         Model model,
                         HttpServletResponse response) {
        Map<String, String> errors = new LinkedHashMap<>();

        LocalDate vacationFrom = formValidator.date(params, "vacationFrom", "Отпуск с", errors);
        LocalDate vacationTo = formValidator.date(params, "vacationTo", "Отпуск по", errors);
        LocalDate applicationDate = formValidator.date(params, "applicationDate", "Дата заявления", errors);

        VacationRequest request = new VacationRequest(
                params.get("organizationName"),
                params.get("employeeFullName"),
                params.get("position"),
                vacationFrom,
                vacationTo,
                applicationDate,
                params.get("directorName")
        );

        return support.submit(request, params, errors, model, response, "vacation",
                output -> vacationService.render(request, output), "vacation.pdf");
    }
}
