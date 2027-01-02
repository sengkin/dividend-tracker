package demo.dividend;

import demo.dividend.HoldingApi.HoldingView;
import demo.dividend.HoldingApi.NewDividend;
import demo.dividend.HoldingApi.NewHolding;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true) // default for the class; the methods that write override it
public class HoldingService {
    private final HoldingRepository repository;

    // Constructor injection: the field can be final, and a unit test can pass a fake without Spring
    public HoldingService(HoldingRepository repository) {
        this.repository = repository;
    }

    public List<HoldingView> list() {
        return repository.findAllWithDividends().stream().map(HoldingView::of).toList();
    }

    public HoldingView get(long id) {
        return HoldingView.of(find(id));
    }

    @Transactional
    public HoldingView create(NewHolding request) {
        // Friendly message for the normal case. The UNIQUE constraint is what protects against two calls at once.
        if (repository.existsByStockCode(request.stockCode())) {
            throw new DuplicateStockException(request.stockCode());
        }
        return HoldingView.of(repository.save(new Holding(request.stockCode(), request.units(), request.unitCost())));
    }

    @Transactional
    public HoldingView addDividend(long id, NewDividend request) {
        Holding holding = find(id);
        holding.addDividend(request.paidOn(), request.perUnit());
        return HoldingView.of(holding); // no save(): Hibernate writes the change at commit (dirty checking / cascade)
    }

    @Transactional
    public void delete(long id) {
        repository.delete(find(id)); // cascade = ALL on Holding.dividends deletes the dividends too
    }

    private Holding find(long id) {
        return repository.findById(id).orElseThrow(() -> new HoldingNotFoundException(id));
    }

    public static class HoldingNotFoundException extends RuntimeException {
        HoldingNotFoundException(long id) { super("No holding with id " + id); }
    }

    public static class DuplicateStockException extends RuntimeException {
        DuplicateStockException(String code) { super("Already tracking " + code); }
    }
}
