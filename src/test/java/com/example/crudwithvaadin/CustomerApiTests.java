package com.example.crudwithvaadin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerApiTests {

    private static final String CUSTOMERS = "/api/customers";
    private static final String JOHN = """
            {"firstName":"John","lastName":"Doe","email":"john@example.com"}
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CustomerRepository repository;

    @Test
    void listsAndFiltersCustomers() throws Exception {
        mvc.perform(get(CUSTOMERS))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value((int) repository.count()));
        mvc.perform(get(CUSTOMERS).param("name", "jAcK"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Jack"));
        mvc.perform(get(CUSTOMERS).param("name", "BAUER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get(CUSTOMERS).param("name", "unmatched-87cc"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void createsReadsUpdatesAndDeletesACustomer() throws Exception {
        var creation = mvc.perform(post(CUSTOMERS).contentType(MediaType.APPLICATION_JSON).content(JOHN))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value("john@example.com"))
                .andReturn();
        String path = creation.getResponse().getHeader("Location");
        assertThat(path).matches("/api/customers/[1-9][0-9]*");
        long id = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));

        try {
            mvc.perform(get(path))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.email").value("john@example.com"));
            mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).content("""
                            {"firstName":"John","lastName":"Doe","email":"updated@example.com"}
                            """))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.email").value("updated@example.com"));
            assertThat(repository.findById(id).orElseThrow().getEmail())
                    .isEqualTo("updated@example.com");
            mvc.perform(delete(path))
                    .andExpect(status().isNoContent())
                    .andExpect(content().string(""));
            mvc.perform(get(path)).andExpect(status().isNotFound());
        } finally {
            repository.deleteById(id);
        }
    }

    @Test
    void rejectsInvalidInputAndReportsMissingCustomers() throws Exception {
        mvc.perform(post(CUSTOMERS).contentType(MediaType.APPLICATION_JSON).content("""
                        {"firstName":"","lastName":"Doe","email":"invalid"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.firstName").exists())
                .andExpect(jsonPath("$.errors.email").exists());
        mvc.perform(post(CUSTOMERS).contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest());
        mvc.perform(get(CUSTOMERS + "/abc")).andExpect(status().isBadRequest());
        mvc.perform(get(CUSTOMERS + "/0")).andExpect(status().isBadRequest());
        String missing = CUSTOMERS + "/999999";
        mvc.perform(get(missing)).andExpect(status().isNotFound());
        mvc.perform(put(missing).contentType(MediaType.APPLICATION_JSON).content(JOHN))
                .andExpect(status().isNotFound());
        mvc.perform(delete(missing)).andExpect(status().isNotFound());
    }

    @Test
    void returnsApplicationInfo() throws Exception {
        mvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(71661))
                .andExpect(jsonPath("$.applicationName").value("First-Java-CRUD-REST"))
                .andExpect(jsonPath("$.version").value("0.0.1-SNAPSHOT"));
    }
}
