package demo.dividend;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SummaryService {
    private final HoldingRepository repository;

    public SummaryService(HoldingRepository repository) {
        this.repository = repository;
    }

    public SummaryView summarize() {
        BigDecimal totalCost = BigDecimal.ZERO;
        BigDecimal totalDividends = BigDecimal.ZERO;
        for (Holding holding : repository.findAllWithDividends()) {
            totalCost = totalCost.add(holding.totalCost());
            totalDividends = totalDividends.add(holding.totalDividends());
        }
        return new SummaryView(
                totalCost.setScale(2, RoundingMode.HALF_UP),
                totalDividends.setScale(2, RoundingMode.HALF_UP));
    }

    public record SummaryView(BigDecimal totalCost, BigDecimal totalDividends) {}
}
