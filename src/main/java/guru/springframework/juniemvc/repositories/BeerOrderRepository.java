package guru.springframework.juniemvc.repositories;

import guru.springframework.juniemvc.entities.BeerOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repository interface for BeerOrder entity
 */
public interface BeerOrderRepository extends JpaRepository<BeerOrder, Integer> {

    /**
     * Find beer orders by customer reference
     * @param customerRef the customer reference
     * @return list of beer orders
     */
    List<BeerOrder> findByCustomerRef(String customerRef);

    /**
     * Find beer orders by status
     * @param status the order status
     * @return list of beer orders
     */
    List<BeerOrder> findByStatus(String status);

    /**
     * Find beer orders by customer reference and status
     * @param customerRef the customer reference
     * @param status the order status
     * @return list of beer orders
     */
    List<BeerOrder> findByCustomerRefAndStatus(String customerRef, String status);

    /**
     * Find beer orders with their order lines (fetch join to avoid N+1 problem)
     * @return list of beer orders with order lines
     */
    @Query("SELECT DISTINCT bo FROM BeerOrder bo LEFT JOIN FETCH bo.beerOrderLines")
    List<BeerOrder> findAllWithOrderLines();

    /**
     * Find beer order by id with order lines (fetch join to avoid N+1 problem)
     * @param id the order id
     * @return beer order with order lines
     */
    @Query("SELECT bo FROM BeerOrder bo LEFT JOIN FETCH bo.beerOrderLines WHERE bo.id = :id")
    BeerOrder findByIdWithOrderLines(@Param("id") Integer id);
}