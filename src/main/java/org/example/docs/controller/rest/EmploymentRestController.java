package org.example.docs.controller.rest;

import jakarta.validation.Valid;
import org.example.docs.model.EmploymentRequest;
import org.example.docs.service.EmploymentService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/documents/employment")
public class EmploymentRestController {

    private final EmploymentService service;

    public EmploymentRestController(EmploymentService service) {
        this.service = service;
    }

    @PostMapping(produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> create(@Valid @RequestBody EmploymentRequest request) {
        byte[] pdf = service.render(request);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"employment.pdf\"")
                .body(pdf);
    }
}
