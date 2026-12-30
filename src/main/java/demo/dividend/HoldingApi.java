package demo.dividend;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** The JSON shapes of the API. Same idea as the VO pattern: database entities never leave the service. */
public final class HoldingApi {
    private HoldingApi() {}

    public record NewHolding(
            @NotBlank @Size(max = 20) String stockCode,
            @Positive int units,
            @NotNull @Positive BigDecimal unitCost) {}

    public record NewDividend(
            @NotNull LocalDate paidOn,
            @NotNull @Positive BigDecimal perUnit) {}

    public record HoldingView(
            Long id, String stockCode, int units,
            BigDecimal totalCost, BigDecimal totalDividends, BigDecimal yieldOnCostPercent) {

        static HoldingView of(Holding h) {
            BigDecimal cost = h.totalCost();
            BigDecimal dividends = h.totalDividends();
            BigDecimal yield = dividends.multiply(BigDecimal.valueOf(100)).divide(cost, 2, RoundingMode.HALF_UP);
            return new HoldingView(h.getId(), h.getStockCode(), h.getUnits(),
                    cost.setScale(2, RoundingMode.HALF_UP), dividends.setScale(2, RoundingMode.HALF_UP), yield);
        }
    }
}
