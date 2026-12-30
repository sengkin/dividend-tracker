package demo.dividend;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Dividend {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // @ManyToOne is EAGER unless you say LAZY
    private Holding holding;
    private LocalDate paidOn;
    private BigDecimal perUnit;

    protected Dividend() {
        // for Hibernate
    }

    Dividend(Holding holding, LocalDate paidOn, BigDecimal perUnit) {
        this.holding = holding;
        this.paidOn = paidOn;
        this.perUnit = perUnit;
    }

    public BigDecimal getPerUnit() { return perUnit; }
}
