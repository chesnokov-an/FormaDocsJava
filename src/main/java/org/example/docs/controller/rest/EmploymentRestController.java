package org.example.docs.controller.rest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.docs.controller.WebUtils;
import org.example.docs.model.EmploymentRequest;
import org.example.docs.service.DocumentJobService;
import org.example.docs.service.EmploymentService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/documents/employment")
@RequiredArgsConstructor
public class EmploymentRestController {

    private final EmploymentService service;
    private final DocumentJobService jobService;

    @PostMapping(produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> create(@Valid @RequestBody EmploymentRequest request) {
        byte[] pdf = jobService.renderAndWait(
                output -> service.render(request, output), "employment.pdf");
        return WebUtils.attachment(pdf, "employment.pdf");
    }
}
