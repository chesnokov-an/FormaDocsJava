package org.example.docs.controller.rest;

import jakarta.validation.Valid;
import org.example.docs.controller.WebUtils;
import org.example.docs.model.VacationRequest;
import org.example.docs.service.DocumentJobService;
import org.example.docs.service.VacationService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/documents/vacation")
public class VacationRestController {

    private final VacationService service;
    private final DocumentJobService jobService;

    public VacationRestController(VacationService service, DocumentJobService jobService) {
        this.service = service;
        this.jobService = jobService;
    }

    @PostMapping(produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> create(@Valid @RequestBody VacationRequest request) {
        byte[] pdf = jobService.renderAndWait(
                output -> service.render(request, output), "vacation.pdf");
        return WebUtils.attachment(pdf, "vacation.pdf");
    }
}
