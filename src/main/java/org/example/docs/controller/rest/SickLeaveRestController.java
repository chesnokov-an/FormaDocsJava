package org.example.docs.controller.rest;

import jakarta.validation.Valid;
import org.example.docs.controller.PdfResponses;
import org.example.docs.model.SickLeaveRequest;
import org.example.docs.service.RenderLimiter;
import org.example.docs.service.SickLeaveService;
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
    private final RenderLimiter limiter;

    public SickLeaveRestController(SickLeaveService service, RenderLimiter limiter) {
        this.service = service;
        this.limiter = limiter;
    }

    @PostMapping(produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> create(@Valid @RequestBody SickLeaveRequest request) {
        byte[] pdf = limiter.execute(() -> service.render(request));
        return PdfResponses.attachment(pdf, "sick-leave.pdf");
    }
}
