package org.example.docs.controller.rest;

import jakarta.validation.Valid;
import org.example.docs.model.ResignationRequest;
import org.example.docs.service.ResignationService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/documents/resignation")
public class ResignationRestController {

    private final ResignationService service;

    public ResignationRestController(ResignationService service) {
        this.service = service;
    }

    @PostMapping(produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> create(@Valid @RequestBody ResignationRequest request) {
        byte[] pdf = service.render(request);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"resignation.pdf\"")
                .body(pdf);
    }
}
