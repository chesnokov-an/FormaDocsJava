package org.example.docs.controller.rest;

import jakarta.validation.Valid;
import org.example.docs.controller.PdfResponses;
import org.example.docs.model.VacationRequest;
import org.example.docs.service.RenderLimiter;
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
    private final RenderLimiter limiter;

    public VacationRestController(VacationService service, RenderLimiter limiter) {
        this.service = service;
        this.limiter = limiter;
    }

    @PostMapping(produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> create(@Valid @RequestBody VacationRequest request) {
        byte[] pdf = limiter.execute(() -> service.render(request));
        return PdfResponses.attachment(pdf, "vacation.pdf");
    }
}
