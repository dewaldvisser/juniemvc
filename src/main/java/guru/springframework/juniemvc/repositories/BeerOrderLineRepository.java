package guru.springframework.juniemvc.repositories;

import guru.springframework.juniemvc.entities.BeerOrderLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repository interface for BeerOrderLine entity
 */
public interface BeerOrderLineRepository extends JpaRepository<BeerOrderLine, Integer> {

    /**
     * Find beer order lines by beer order id
     * @param beerOrderId the beer order id
     * @return list of beer order lines
     */
    List<BeerOrderLine> findByBeerOrderId(Integer beerOrderId);

    /**
     * Find beer order lines by beer id
     * @param beerId the beer id
     * @return list of beer order lines
     */
    List<BeerOrderLine> findByBeerId(Integer beerId);

    /**
     * Find beer order lines by status
     * @param status the line status
     * @return list of beer order lines
     */
    List<BeerOrderLine> findByStatus(String status);

    /**
     * Find beer order lines with beer details (fetch join to avoid N+1 problem)
     * @param beerOrderId the beer order id
     * @return list of beer order lines with beer details
     */
    @Query("SELECT bol FROM BeerOrderLine bol LEFT JOIN FETCH bol.beer WHERE bol.beerOrder.id = :beerOrderId")
    List<BeerOrderLine> findByBeerOrderIdWithBeer(@Param("beerOrderId") Integer beerOrderId);

    /**
     * Find beer order lines that need allocation (quantity allocated < order quantity)
     * @return list of beer order lines needing allocation
     */
    @Query("SELECT bol FROM BeerOrderLine bol WHERE bol.quantityAllocated < bol.orderQuantity")
    List<BeerOrderLine> findLinesNeedingAllocation();
}