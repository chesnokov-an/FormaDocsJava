package org.example.docs.service;

import org.example.docs.model.VacationRequest;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class VacationService {

    private final TypstRenderer renderer;

    public VacationService(TypstRenderer renderer) {
        this.renderer = renderer;
    }

    public byte[] render(VacationRequest request) {
        Map<String, String> data = Map.of(
                "organizationName", request.organizationName(),
                "employeeFullName", request.employeeFullName(),
                "position", request.position(),
                "vacationFrom", request.vacationFrom().toString(),
                "vacationTo", request.vacationTo().toString(),
                "applicationDate", request.applicationDate().toString(),
                "directorName", request.directorName()
        );

        return renderer.render("vacation", data);
    }
}
