package demo.dividend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Integration test: real Spring, real SQL, simulated HTTP. Each test rolls back, so they do not affect each other. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DeleteHoldingTest {
    @Autowired MockMvc mvc;
    @Autowired HoldingRepository repository;
    @Autowired JdbcTemplate jdbcTemplate;
    @Autowired EntityManager entityManager;

    @Test
    void deletesHoldingAndReturns204() throws Exception {
        long id = demoBankId();

        mvc.perform(delete("/api/holdings/" + id)).andExpect(status().isNoContent());

        mvc.perform(get("/api/holdings/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void deletingHoldingDeletesItsDividendsToo() throws Exception {
        long id = demoBankId();
        assertThat(dividendCount(id)).isGreaterThan(0);

        mvc.perform(delete("/api/holdings/" + id)).andExpect(status().isNoContent());
        entityManager.flush(); // force the deferred DELETE so the JDBC check below can see it

        assertThat(dividendCount(id)).isEqualTo(0);
    }

    @Test
    void deletingUnknownIdReturns404() throws Exception {
        mvc.perform(delete("/api/holdings/999999")).andExpect(status().isNotFound());
    }

    private long demoBankId() {
        return repository.findAllWithDividends().stream()
                .filter(h -> h.getStockCode().equals("DEMO-BANK"))
                .findFirst().orElseThrow()
                .getId();
    }

    private int dividendCount(long holdingId) {
        Integer count = jdbcTemplate.queryForObject(
                "select count(*) from dividend where holding_id = ?", Integer.class, holdingId);
        return count == null ? 0 : count;
    }
}
