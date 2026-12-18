package org.example.docs.service;

import org.example.docs.model.SickLeaveRequest;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class SickLeaveService {

    private final TypstRenderer renderer;

    public SickLeaveService(TypstRenderer renderer) {
        this.renderer = renderer;
    }

    public byte[] render(SickLeaveRequest request) {
        Map<String, String> data = Map.of(
                "organizationName", request.organizationName(),
                "employeeFullName", request.employeeFullName(),
                "position", request.position(),
                "certificateNumber", request.certificateNumber(),
                "sickLeaveFrom", request.sickLeaveFrom().toString(),
                "sickLeaveTo", request.sickLeaveTo().toString(),
                "issueDate", request.issueDate().toString(),
                "directorName", request.directorName()
        );

        return renderer.render("sick-leave", data);
    }
}
