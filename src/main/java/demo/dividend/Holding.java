package demo.dividend;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Holding {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String stockCode;
    private int units;
    private BigDecimal unitCost; // money is BigDecimal, never double

    // Optimistic locking: of two people saving the same row, the second gets an error, not a silent overwrite
    @Version
    private long version;

    @OneToMany(mappedBy = "holding", cascade = CascadeType.ALL) // LAZY by default
    private List<Dividend> dividends = new ArrayList<>();

    protected Holding() {
        // for Hibernate
    }

    public Holding(String stockCode, int units, BigDecimal unitCost) {
        this.stockCode = stockCode;
        this.units = units;
        this.unitCost = unitCost;
    }

    public void addDividend(LocalDate paidOn, BigDecimal perUnit) {
        dividends.add(new Dividend(this, paidOn, perUnit));
    }

    public BigDecimal totalCost() {
        return unitCost.multiply(BigDecimal.valueOf(units));
    }

    public BigDecimal totalDividends() {
        return dividends.stream()
                .map(d -> d.getPerUnit().multiply(BigDecimal.valueOf(units)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() { return id; }
    public String getStockCode() { return stockCode; }
    public int getUnits() { return units; }
}
