package com.example.crudwithvaadin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CustomerStatisticsTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CustomerRepository repository;

    @Test
    void countsTheCustomersCurrentlyStored() throws Exception {
        long before = repository.count();
        expectTotal(before);

        Customer added = repository.saveAndFlush(new Customer("Ada", "Lovelace", "ada.lovelace@example.com"));
        expectTotal(before + 1);

        repository.delete(added);
        repository.flush();
        expectTotal(before);
    }

    private void expectTotal(long expected) throws Exception {
        mvc.perform(get("/api/customers/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCustomers").value((int) expected))
                .andExpect(jsonPath("$.contributorStudentId").value("72354"));
    }
}
