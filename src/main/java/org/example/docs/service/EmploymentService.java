package org.example.docs.service;

import org.example.docs.model.EmploymentRequest;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.Map;

@Service
public class EmploymentService {

    private final TypstRenderer renderer;

    public EmploymentService(TypstRenderer renderer) {
        this.renderer = renderer;
    }

    public byte[] render(EmploymentRequest request) {
        return renderer.render("employment", data(request));
    }

    public void render(EmploymentRequest request, Path output) {
        renderer.render("employment", data(request), output);
    }

    private static Map<String, String> data(EmploymentRequest request) {
        return Map.of(
                "organizationName", request.organizationName(),
                "employeeFullName", request.employeeFullName(),
                "position", request.position(),
                "employmentDate", request.employmentDate().toString(),
                "salary", MoneyFormatter.format(request.salary()),
                "issueDate", request.issueDate().toString(),
                "directorName", request.directorName()
        );
    }
}
