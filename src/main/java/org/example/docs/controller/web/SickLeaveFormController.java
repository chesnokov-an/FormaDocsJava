package org.example.docs.controller.web;

import jakarta.servlet.http.HttpServletResponse;
import org.example.docs.model.SickLeaveRequest;
import org.example.docs.service.SickLeaveService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class SickLeaveFormController {

    private final SickLeaveService sickLeaveService;
    private final FormSupport support;

    public SickLeaveFormController(SickLeaveService sickLeaveService, FormSupport support) {
        this.sickLeaveService = sickLeaveService;
        this.support = support;
    }

    @PostMapping("/forms/sick-leave")
    public String create(@RequestParam Map<String, String> params,
                         Model model,
                         HttpServletResponse response) {
        Map<String, String> errors = new LinkedHashMap<>();

        LocalDate sickLeaveFrom = support.date(params, "sickLeaveFrom", "Больничный с", errors);
        LocalDate sickLeaveTo = support.date(params, "sickLeaveTo", "Больничный по", errors);
        LocalDate issueDate = support.date(params, "issueDate", "Дата выдачи", errors);

        SickLeaveRequest request = new SickLeaveRequest(
                params.get("organizationName"),
                params.get("employeeFullName"),
                params.get("position"),
                params.get("certificateNumber"),
                sickLeaveFrom,
                sickLeaveTo,
                issueDate,
                params.get("directorName")
        );

        return support.submit(request, params, errors, model, response, "sickLeave",
                () -> sickLeaveService.render(request), "sick-leave.pdf");
    }
}
