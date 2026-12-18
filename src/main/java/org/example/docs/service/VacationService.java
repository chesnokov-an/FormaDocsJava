package org.example.docs.service;

import org.example.docs.model.VacationRequest;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.Map;

@Service
public class VacationService {

    private final TypstRenderer renderer;

    public VacationService(TypstRenderer renderer) {
        this.renderer = renderer;
    }

    public byte[] render(VacationRequest request) {
        return renderer.render("vacation", data(request));
    }

    public void render(VacationRequest request, Path output) {
        renderer.render("vacation", data(request), output);
    }

    private static Map<String, String> data(VacationRequest request) {
        return Map.of(
                "organizationName", request.organizationName(),
                "employeeFullName", request.employeeFullName(),
                "position", request.position(),
                "vacationFrom", request.vacationFrom().toString(),
                "vacationTo", request.vacationTo().toString(),
                "applicationDate", request.applicationDate().toString(),
                "directorName", request.directorName()
        );
    }
}
