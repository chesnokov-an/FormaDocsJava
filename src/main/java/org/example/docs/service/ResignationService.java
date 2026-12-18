package org.example.docs.service;

import org.example.docs.model.ResignationRequest;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.Map;

@Service
public class ResignationService {

    private final TypstRenderer renderer;

    public ResignationService(TypstRenderer renderer) {
        this.renderer = renderer;
    }

    public byte[] render(ResignationRequest request) {
        return renderer.render("resignation", data(request));
    }

    public void render(ResignationRequest request, Path output) {
        renderer.render("resignation", data(request), output);
    }

    private static Map<String, String> data(ResignationRequest request) {
        return Map.of(
                "organizationName", request.organizationName(),
                "employeeFullName", request.employeeFullName(),
                "position", request.position(),
                "resignationDate", request.resignationDate().toString(),
                "applicationDate", request.applicationDate().toString(),
                "directorName", request.directorName()
        );
    }
}
