package org.example.docs.controller.web;

import jakarta.servlet.http.HttpServletResponse;
import org.example.docs.service.DocumentJobService;
import org.example.docs.service.PdfRenderer;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

import java.util.Map;

@Component
public class FormSupport {

    private final DocumentJobService jobService;
    private final FormValidator formValidator;

    public FormSupport(DocumentJobService jobService, FormValidator formValidator) {
        this.jobService = jobService;
        this.formValidator = formValidator;
    }

    public <T> String submit(T request, Map<String, String> params,
                             Map<String, String> errors, Model model,
                             HttpServletResponse response, String form,
                             PdfRenderer renderer, String filename) {
        formValidator.validate(request, errors);

        if (!errors.isEmpty()) {
            return showErrors(model, response, form, params, errors);
        }

        return enqueue(model, response, form, params, renderer, filename);
    }

    private String showErrors(Model model, HttpServletResponse response,
                              String form, Map<String, String> params,
                              Map<String, String> errors) {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        emptyForms(model);
        model.addAttribute(form + "Values", params);
        model.addAttribute(form + "Errors", errors);
        return "index";
    }

    private String enqueue(Model model, HttpServletResponse response,
                           String form, Map<String, String> params,
                           PdfRenderer renderer, String filename) {
        try {
            DocumentJobService.Job job = jobService.submit(renderer, filename);
            return "redirect:/jobs/" + job.getId();
        } catch (DocumentJobService.QueueFullException e) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            emptyForms(model);
            model.addAttribute(form + "Values", params);
            model.addAttribute("generalError", "Сервис перегружен. Попробуйте через минуту.");
            return "index";
        }
    }

    public void emptyForms(Model model) {
        model.addAttribute("employmentValues", Map.of());
        model.addAttribute("employmentErrors", Map.of());
        model.addAttribute("sickLeaveValues", Map.of());
        model.addAttribute("sickLeaveErrors", Map.of());
        model.addAttribute("vacationValues", Map.of());
        model.addAttribute("vacationErrors", Map.of());
        model.addAttribute("resignationValues", Map.of());
        model.addAttribute("resignationErrors", Map.of());
    }
}
