package demo.dividend;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Spring Data writes the implementation. Replaces a GenericDAO class. */
public interface HoldingRepository extends JpaRepository<Holding, Long> {

    boolean existsByStockCode(String stockCode); // the query is built from the method name

    // Loads holdings AND dividends in one SQL join. With plain findAll() there is one more query per holding (N+1).
    @EntityGraph(attributePaths = "dividends")
    @Query("select h from Holding h order by h.stockCode")
    List<Holding> findAllWithDividends();
}
