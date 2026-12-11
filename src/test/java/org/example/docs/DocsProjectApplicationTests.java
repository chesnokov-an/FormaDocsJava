package org.example.docs;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DocsProjectApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
    }

    @Test
    void healthReturnsOk() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"))
                .andExpect(jsonPath("$.service").value("docs-project"));
    }

    @Test
    void servesDocumentForm() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"employment-form\"")))
                .andExpect(content().string(containsString("id=\"sick-leave-form\"")))
                .andExpect(content().string(containsString("id=\"vacation-form\"")))
                .andExpect(content().string(containsString("id=\"resignation-form\"")));
    }

    @Test
    void formSubmitReturnsPdf() throws Exception {
        mockMvc.perform(post("/forms/employment")
                        .param("organizationName", "ООО Ромашка")
                        .param("employeeFullName", "Иванов Иван Иванович")
                        .param("position", "Ведущий инженер")
                        .param("employmentDate", "2022-03-01")
                        .param("salary", "150000.00")
                        .param("issueDate", "2026-01-01")
                        .param("directorName", "Петров Пётр Петрович"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }

    @Test
    void formSubmitShowsValidationErrors() throws Exception {
        mockMvc.perform(post("/forms/sick-leave")
                        .param("organizationName", "ООО Ромашка")
                        .param("employeeFullName", "Иванов Иван Иванович")
                        .param("position", "Инженер")
                        .param("certificateNumber", "СЛ-2026/042")
                        .param("sickLeaveFrom", "2026-11-18")
                        .param("sickLeaveTo", "2026-11-10")
                        .param("issueDate", "2026-11-19")
                        .param("directorName", "Петров Пётр Петрович"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("class=\"field-error\"")));
    }

    @Test
    void vacationFormSubmitReturnsPdf() throws Exception {
        mockMvc.perform(post("/forms/vacation")
                        .param("organizationName", "ООО Ромашка")
                        .param("employeeFullName", "Иванов Иван Иванович")
                        .param("position", "Инженер")
                        .param("vacationFrom", "2026-02-01")
                        .param("vacationTo", "2026-02-14")
                        .param("applicationDate", "2026-01-01")
                        .param("directorName", "Петров Пётр Петрович"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }

    @Test
    void resignationFormSubmitReturnsPdf() throws Exception {
        mockMvc.perform(post("/forms/resignation")
                        .param("organizationName", "ООО Ромашка")
                        .param("employeeFullName", "Иванов Иван Иванович")
                        .param("position", "Инженер")
                        .param("resignationDate", "2026-02-01")
                        .param("applicationDate", "2026-01-01")
                        .param("directorName", "Петров Пётр Петрович"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }
}
