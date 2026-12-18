package org.example.docs.controller.rest;

import jakarta.validation.Valid;
import org.example.docs.controller.PdfResponses;
import org.example.docs.model.ResignationRequest;
import org.example.docs.service.RenderLimiter;
import org.example.docs.service.ResignationService;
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
    private final RenderLimiter limiter;

    public ResignationRestController(ResignationService service, RenderLimiter limiter) {
        this.service = service;
        this.limiter = limiter;
    }

    @PostMapping(produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> create(@Valid @RequestBody ResignationRequest request) {
        byte[] pdf = limiter.execute(() -> service.render(request));
        return PdfResponses.attachment(pdf, "resignation.pdf");
    }
}
