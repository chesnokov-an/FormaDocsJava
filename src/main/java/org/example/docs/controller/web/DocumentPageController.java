package org.example.docs.controller.web;

import org.example.docs.controller.PdfResponses;
import org.example.docs.service.DocumentJobService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Controller
public class DocumentPageController {

    private final DocumentJobService jobService;
    private final FormSupport support;

    public DocumentPageController(DocumentJobService jobService, FormSupport support) {
        this.jobService = jobService;
        this.support = support;
    }

    @GetMapping("/")
    public String index(Model model) {
        support.emptyForms(model);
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
        return PdfResponses.attachment(jobService.read(job), job.getFilename());
    }
}
