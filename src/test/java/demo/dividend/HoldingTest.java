package demo.dividend;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Unit test: no Spring, no database, runs in milliseconds. */
class HoldingTest {
    @Test
    void addsUpDividendsForAllUnits() {
        Holding holding = new Holding("TEST", 1000, new BigDecimal("2.00"));
        holding.addDividend(LocalDate.of(2026, 1, 1), new BigDecimal("0.05"));
        holding.addDividend(LocalDate.of(2026, 7, 1), new BigDecimal("0.03"));

        assertThat(holding.totalDividends()).isEqualByComparingTo("80");
        assertThat(HoldingApi.HoldingView.of(holding).yieldOnCostPercent()).isEqualByComparingTo("4.00");
    }
}
