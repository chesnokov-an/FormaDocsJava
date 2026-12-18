package org.example.docs.service;

import org.example.docs.model.EmploymentRequest;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class EmploymentService {

    private final TypstRenderer renderer;

    public EmploymentService(TypstRenderer renderer) {
        this.renderer = renderer;
    }

    public byte[] render(EmploymentRequest request) {
        Map<String, String> data = Map.of(
                "organizationName", request.organizationName(),
                "employeeFullName", request.employeeFullName(),
                "position", request.position(),
                "employmentDate", request.employmentDate().toString(),
                "salary", MoneyFormatter.format(request.salary()),
                "issueDate", request.issueDate().toString(),
                "directorName", request.directorName()
        );

        return renderer.render("employment", data);
    }
}
