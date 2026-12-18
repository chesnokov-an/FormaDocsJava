package org.example.docs.controller.rest;

import jakarta.validation.Valid;
import org.example.docs.model.SickLeaveRequest;
import org.example.docs.service.SickLeaveService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/documents/sick-leave")
public class SickLeaveRestController {

    private final SickLeaveService service;

    public SickLeaveRestController(SickLeaveService service) {
        this.service = service;
    }

    @PostMapping(produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> create(@Valid @RequestBody SickLeaveRequest request) {
        byte[] pdf = service.render(request);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"sick-leave.pdf\"")
                .body(pdf);
    }
}
