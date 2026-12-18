package org.example.docs.controller.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EmploymentRestControllerTest {

    private static final String VALID_REQUEST = """
            {
              "organizationName": "ООО «Ромашка»",
              "employeeFullName": "Иванов Иван Иванович",
              "position": "Ведущий инженер",
              "employmentDate": "2022-03-01",
              "salary": 150000.00,
              "issueDate": "2026-01-01",
              "directorName": "Петров Пётр Петрович"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsPdfForValidRequest() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/documents/employment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"employment.pdf\""
                ))
                .andReturn();

        byte[] pdf = result.getResponse().getContentAsByteArray();
        assertTrue(pdf.length > 1000);
        assertEquals("%PDF-", new String(pdf, 0, 5, StandardCharsets.US_ASCII));
    }

    @Test
    void rejectsInvalidFields() throws Exception {
        String request = """
                {
                  "organizationName": "",
                  "employeeFullName": "",
                  "position": "",
                  "employmentDate": "2022-03-01",
                  "salary": -1,
                  "issueDate": "2020-01-01",
                  "directorName": ""
                }
                """;

        mockMvc.perform(post("/api/documents/employment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.organizationName").exists())
                .andExpect(jsonPath("$.errors.issueDateValid").exists());
    }

    @Test
    void rejectsUnknownField() throws Exception {
        String request = VALID_REQUEST.replace(
                "\"directorName\": \"Петров Пётр Петрович\"",
                "\"directorName\": \"Петров Пётр Петрович\", \"typo\": \"x\""
        );

        mockMvc.perform(post("/api/documents/employment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Malformed request"));
    }
}
