package org.example.docs.controller.web;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.example.docs.model.EmploymentRequest;
import org.example.docs.model.ResignationRequest;
import org.example.docs.model.SickLeaveRequest;
import org.example.docs.model.VacationRequest;
import org.example.docs.service.DocumentJobService;
import org.example.docs.service.EmploymentService;
import org.example.docs.service.ResignationService;
import org.example.docs.service.SickLeaveService;
import org.example.docs.service.VacationService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

@Controller
public class DocumentFormController {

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

    private final EmploymentService employmentService;
    private final SickLeaveService sickLeaveService;
    private final VacationService vacationService;
    private final ResignationService resignationService;
    private final DocumentJobService jobService;
    private final Validator validator;

    public DocumentFormController(EmploymentService employmentService,
                                  SickLeaveService sickLeaveService,
                                  VacationService vacationService,
                                  ResignationService resignationService,
                                  DocumentJobService jobService,
                                  Validator validator) {
        this.employmentService = employmentService;
        this.sickLeaveService = sickLeaveService;
        this.vacationService = vacationService;
        this.resignationService = resignationService;
        this.jobService = jobService;
        this.validator = validator;
    }

    @GetMapping("/")
    public String index(Model model) {
        emptyForms(model);
        return "index";
    }

    @GetMapping("/jobs/{id}")
    public String jobStatus(@PathVariable UUID id, Model model) {
        DocumentJobService.Job job = jobService.find(id);
        if (job == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Задание не найдено");
        }
        model.addAttribute("job", job);
        return "job";
    }

    @GetMapping("/jobs/{id}/file")
    public ResponseEntity<byte[]> jobFile(@PathVariable UUID id) {
        DocumentJobService.Job job = jobService.find(id);
        if (job == null || !job.isDone()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Файл ещё не готов");
        }
        return pdf(jobService.read(job), job.getFilename());
    }

    @PostMapping("/forms/employment")
    public Object createEmployment(@RequestParam Map<String, String> params,
                                   Model model,
                                   HttpServletResponse response) {
        Map<String, String> errors = new LinkedHashMap<>();

        LocalDate employmentDate = date(params, "employmentDate", "Дата приёма", errors);
        BigDecimal salary = money(params, errors);
        LocalDate issueDate = date(params, "issueDate", "Дата выдачи", errors);

        EmploymentRequest request = new EmploymentRequest(
                params.get("organizationName"),
                params.get("employeeFullName"),
                params.get("position"),
                employmentDate,
                salary,
                issueDate,
                params.get("directorName")
        );

        validate(request, errors);

        if (!errors.isEmpty()) {
            return showErrors(model, response, "employment", params, errors);
        }

        return enqueue(model, response, "employment", params,
                () -> employmentService.render(request), "employment.pdf");
    }


    @PostMapping("/forms/sick-leave")
    public Object createSickLeave(@RequestParam Map<String, String> params,
                                  Model model,
                                  HttpServletResponse response) {
        Map<String, String> errors = new LinkedHashMap<>();

        LocalDate sickLeaveFrom = date(params, "sickLeaveFrom", "Больничный с", errors);
        LocalDate sickLeaveTo = date(params, "sickLeaveTo", "Больничный по", errors);
        LocalDate issueDate = date(params, "issueDate", "Дата выдачи", errors);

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

        validate(request, errors);

        if (!errors.isEmpty()) {
            return showErrors(model, response, "sickLeave", params, errors);
        }

        return enqueue(model, response, "sickLeave", params,
                () -> sickLeaveService.render(request), "sick-leave.pdf");
    }

    @PostMapping("/forms/vacation")
    public Object createVacation(@RequestParam Map<String, String> params,
                                 Model model,
                                 HttpServletResponse response) {
        Map<String, String> errors = new LinkedHashMap<>();

        LocalDate vacationFrom = date(params, "vacationFrom", "Отпуск с", errors);
        LocalDate vacationTo = date(params, "vacationTo", "Отпуск по", errors);
        LocalDate applicationDate = date(params, "applicationDate", "Дата заявления", errors);

        VacationRequest request = new VacationRequest(
                params.get("organizationName"),
                params.get("employeeFullName"),
                params.get("position"),
                vacationFrom,
                vacationTo,
                applicationDate,
                params.get("directorName")
        );

        validate(request, errors);

        if (!errors.isEmpty()) {
            return showErrors(model, response, "vacation", params, errors);
        }

        return enqueue(model, response, "vacation", params,
                () -> vacationService.render(request), "vacation.pdf");
    }

    @PostMapping("/forms/resignation")
    public Object createResignation(@RequestParam Map<String, String> params,
                                    Model model,
                                    HttpServletResponse response) {
        Map<String, String> errors = new LinkedHashMap<>();

        LocalDate resignationDate = date(params, "resignationDate", "Дата увольнения", errors);
        LocalDate applicationDate = date(params, "applicationDate", "Дата заявления", errors);

        ResignationRequest request = new ResignationRequest(
                params.get("organizationName"),
                params.get("employeeFullName"),
                params.get("position"),
                resignationDate,
                applicationDate,
                params.get("directorName")
        );

        validate(request, errors);

        if (!errors.isEmpty()) {
            return showErrors(model, response, "resignation", params, errors);
        }

        return enqueue(model, response, "resignation", params,
                () -> resignationService.render(request), "resignation.pdf");
    }

    private String enqueue(Model model, HttpServletResponse response,
                           String form, Map<String, String> params,
                           Supplier<byte[]> renderer, String filename) {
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

    private String showErrors(Model model, HttpServletResponse response,
                              String form, Map<String, String> params,
                              Map<String, String> errors) {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        emptyForms(model);
        model.addAttribute(form + "Values", params);
        model.addAttribute(form + "Errors", errors);
        return "index";
    }

    private LocalDate date(Map<String, String> params, String field, String label,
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

    private BigDecimal money(Map<String, String> params, Map<String, String> errors) {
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

    private <T> void validate(T request, Map<String, String> errors) {
        Set<ConstraintViolation<T>> violations = validator.validate(request);
        for (ConstraintViolation<T> violation : violations) {
            String path = violation.getPropertyPath().toString();
            String field = path.substring(path.lastIndexOf('.') + 1);
            String label = LABELS.get(field);
            errors.putIfAbsent(field,
                    (label == null ? field : label) + ": " + violation.getMessage());
        }
    }

    private void emptyForms(Model model) {
        model.addAttribute("employmentValues", Map.of());
        model.addAttribute("employmentErrors", Map.of());
        model.addAttribute("sickLeaveValues", Map.of());
        model.addAttribute("sickLeaveErrors", Map.of());
        model.addAttribute("vacationValues", Map.of());
        model.addAttribute("vacationErrors", Map.of());
        model.addAttribute("resignationValues", Map.of());
        model.addAttribute("resignationErrors", Map.of());
    }

    private ResponseEntity<byte[]> pdf(byte[] bytes, String filename) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\"")
                .body(bytes);
    }
}
