package org.example.docs.service;

import org.example.docs.model.SickLeaveRequest;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.Map;

@Service
public class SickLeaveService {

    private final TypstRenderer renderer;

    public SickLeaveService(TypstRenderer renderer) {
        this.renderer = renderer;
    }

    public byte[] render(SickLeaveRequest request) {
        return renderer.render("sick-leave", data(request));
    }

    public void render(SickLeaveRequest request, Path output) {
        renderer.render("sick-leave", data(request), output);
    }

    private static Map<String, String> data(SickLeaveRequest request) {
        return Map.of(
                "organizationName", request.organizationName(),
                "employeeFullName", request.employeeFullName(),
                "position", request.position(),
                "certificateNumber", request.certificateNumber(),
                "sickLeaveFrom", request.sickLeaveFrom().toString(),
                "sickLeaveTo", request.sickLeaveTo().toString(),
                "issueDate", request.issueDate().toString(),
                "directorName", request.directorName()
        );
    }
}
