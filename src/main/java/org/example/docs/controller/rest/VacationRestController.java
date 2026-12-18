package org.example.docs.controller.rest;

import jakarta.validation.Valid;
import org.example.docs.model.VacationRequest;
import org.example.docs.service.VacationService;
import org.springframework.http.HttpHeaders;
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

    public VacationRestController(VacationService service) {
        this.service = service;
    }

    @PostMapping(produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> create(@Valid @RequestBody VacationRequest request) {
        byte[] pdf = service.render(request);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"vacation.pdf\"")
                .body(pdf);
    }
}
