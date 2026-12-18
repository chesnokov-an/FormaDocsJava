package org.example.docs.service;

import org.example.docs.model.ResignationRequest;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ResignationService {

    private final TypstRenderer renderer;

    public ResignationService(TypstRenderer renderer) {
        this.renderer = renderer;
    }

    public byte[] render(ResignationRequest request) {
        Map<String, String> data = Map.of(
                "organizationName", request.organizationName(),
                "employeeFullName", request.employeeFullName(),
                "position", request.position(),
                "resignationDate", request.resignationDate().toString(),
                "applicationDate", request.applicationDate().toString(),
                "directorName", request.directorName()
        );

        return renderer.render("resignation", data);
    }
}
