package org.example.docs.controller.web;

import jakarta.servlet.http.HttpServletResponse;
import org.example.docs.model.ResignationRequest;
import org.example.docs.service.ResignationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class ResignationFormController {

    private final ResignationService resignationService;
    private final FormValidator formValidator;
    private final FormSupport support;

    public ResignationFormController(ResignationService resignationService,
                                     FormValidator formValidator,
                                     FormSupport support) {
        this.resignationService = resignationService;
        this.formValidator = formValidator;
        this.support = support;
    }

    @PostMapping("/forms/resignation")
    public String create(@RequestParam Map<String, String> params,
                         Model model,
                         HttpServletResponse response) {
        Map<String, String> errors = new LinkedHashMap<>();

        LocalDate resignationDate = formValidator.date(params, "resignationDate", "Дата увольнения", errors);
        LocalDate applicationDate = formValidator.date(params, "applicationDate", "Дата заявления", errors);

        ResignationRequest request = new ResignationRequest(
                params.get("organizationName"),
                params.get("employeeFullName"),
                params.get("position"),
                resignationDate,
                applicationDate,
                params.get("directorName")
        );

        return support.submit(request, params, errors, model, response, "resignation",
                output -> resignationService.render(request, output), "resignation.pdf");
    }
}
