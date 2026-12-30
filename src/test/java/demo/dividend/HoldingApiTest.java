package demo.dividend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Integration test: real Spring, real SQL, simulated HTTP. Each test rolls back, so they do not affect each other. */
@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@AutoConfigureMockMvc
@Transactional
class HoldingApiTest {
    @Autowired MockMvc mvc;
    @Autowired HoldingRepository repository;
    @Autowired EntityManager entityManager;
    @Autowired EntityManagerFactory factory;

    @Test
    void listsHoldingsWithYield() throws Exception {
        mvc.perform(get("/api/holdings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].stockCode").value("DEMO-BANK"))
                .andExpect(jsonPath("$[0].totalDividends").value(480.00))
                .andExpect(jsonPath("$[0].yieldOnCostPercent").value(6.00));
    }

    @Test
    void createsHoldingThenAddsDividend() throws Exception {
        String location = mvc.perform(json("/api/holdings", """
                        {"stockCode":"DEMO-TECH","units":100,"unitCost":5}"""))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(json(location + "/dividends", """
                        {"paidOn":"2026-12-01","perUnit":0.10}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDividends").value(10.00))
                .andExpect(jsonPath("$.yieldOnCostPercent").value(2.00));
    }

    @Test
    void rejectsBadInputDuplicatesAndUnknownIds() throws Exception {
        mvc.perform(json("/api/holdings", """
                {"stockCode":"","units":-1,"unitCost":5}""")).andExpect(status().isBadRequest());
        mvc.perform(json("/api/holdings", """
                {"stockCode":"DEMO-BANK","units":1,"unitCost":5}""")).andExpect(status().isConflict());
        mvc.perform(get("/api/holdings/999999")).andExpect(status().isNotFound());
    }

    /** The favourite Hibernate interview question, proved with numbers. */
    @Test
    void entityGraphAvoidsNPlusOne() {
        Statistics stats = factory.unwrap(SessionFactory.class).getStatistics();

        stats.clear();
        repository.findAll().forEach(Holding::totalDividends);
        assertThat(stats.getPrepareStatementCount()).isEqualTo(3); // 1 for the list + 1 for each of the 2 holdings

        entityManager.clear(); // forget the loaded objects, so the second measurement is fair
        stats.clear();
        repository.findAllWithDividends().forEach(Holding::totalDividends);
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
    }

    private static org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder json(String url, String body) {
        return post(url).contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
