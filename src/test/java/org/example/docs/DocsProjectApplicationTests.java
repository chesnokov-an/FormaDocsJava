package org.example.docs;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
    void employmentFormCreatesJobAndPdf() throws Exception {
        byte[] pdf = submitAndWait("/forms/employment", Map.of(
                "organizationName", "ООО Ромашка",
                "employeeFullName", "Иванов Иван Иванович",
                "position", "Ведущий инженер",
                "employmentDate", "2022-03-01",
                "salary", "150000.00",
                "issueDate", "2026-01-01",
                "directorName", "Петров Пётр Петрович"
        ));

        assertEquals("%PDF-", new String(pdf, 0, 5, StandardCharsets.US_ASCII));
    }

    @Test
    void vacationFormCreatesJobAndPdf() throws Exception {
        byte[] pdf = submitAndWait("/forms/vacation", Map.of(
                "organizationName", "ООО Ромашка",
                "employeeFullName", "Иванов Иван Иванович",
                "position", "Инженер",
                "vacationFrom", "2026-02-01",
                "vacationTo", "2026-02-14",
                "applicationDate", "2026-01-01",
                "directorName", "Петров Пётр Петрович"
        ));

        assertEquals("%PDF-", new String(pdf, 0, 5, StandardCharsets.US_ASCII));
    }

    @Test
    void resignationFormCreatesJobAndPdf() throws Exception {
        byte[] pdf = submitAndWait("/forms/resignation", Map.of(
                "organizationName", "ООО Ромашка",
                "employeeFullName", "Иванов Иван Иванович",
                "position", "Инженер",
                "resignationDate", "2026-02-01",
                "applicationDate", "2026-01-01",
                "directorName", "Петров Пётр Петрович"
        ));

        assertEquals("%PDF-", new String(pdf, 0, 5, StandardCharsets.US_ASCII));
    }

    @Test
    void jobStatusPageOpens() throws Exception {
        MvcResult result = mockMvc.perform(post("/forms/vacation")
                        .param("organizationName", "ООО Ромашка")
                        .param("employeeFullName", "Иванов Иван Иванович")
                        .param("position", "Инженер")
                        .param("vacationFrom", "2026-02-01")
                        .param("vacationTo", "2026-02-14")
                        .param("applicationDate", "2026-01-01")
                        .param("directorName", "Петров Пётр Петрович"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        String location = result.getResponse().getRedirectedUrl();
        assertNotNull(location);

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"job-page\"")));
    }

    private byte[] submitAndWait(String url, Map<String, String> params) throws Exception {
        MockHttpServletRequestBuilder request = post(url);
        params.forEach(request::param);

        MvcResult result = mockMvc.perform(request)
                .andExpect(status().is3xxRedirection())
                .andReturn();

        String location = result.getResponse().getRedirectedUrl();
        assertNotNull(location);

        for (int attempt = 0; attempt < 100; attempt++) {
            MvcResult file = mockMvc.perform(get(location + "/file")).andReturn();
            if (file.getResponse().getStatus() == 200) {
                return file.getResponse().getContentAsByteArray();
            }
            Thread.sleep(100);
        }

        throw new AssertionError("Задание не завершилось: " + location);
    }
}
