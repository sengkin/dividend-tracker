package demo.dividend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Integration test: real Spring, real SQL, simulated HTTP. Each test rolls back, so they do not affect each other. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SummaryTest {
    @Autowired MockMvc mvc;
    @Autowired HoldingRepository repository;

    @Test
    void summarizesAllHoldings() throws Exception {
        mvc.perform(get("/api/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCost").value(11000.00))
                .andExpect(jsonPath("$.totalDividends").value(570.00));
    }

    @Test
    void returnsZeroWhenNoHoldings() throws Exception {
        repository.deleteAll();

        mvc.perform(get("/api/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCost").value(0.00))
                .andExpect(jsonPath("$.totalDividends").value(0.00));
    }
}
