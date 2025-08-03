package guru.springframework.juniemvc.repositories;

import guru.springframework.juniemvc.entities.Beer;
import guru.springframework.juniemvc.entities.BeerOrder;
import guru.springframework.juniemvc.entities.BeerOrderLine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository tests for BeerOrderRepository
 */
@DataJpaTest
class BeerOrderRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BeerOrderRepository beerOrderRepository;

    private Beer testBeer;
    private BeerOrder testOrder1;
    private BeerOrder testOrder2;
    private BeerOrder testOrder3;

    @BeforeEach
    void setUp() {
        // Create test beer
        testBeer = Beer.builder()
                .beerName("Test Beer")
                .beerStyle("IPA")
                .upc("123456789")
                .quantityOnHand(100)
                .price(new BigDecimal("12.99"))
                .build();
        entityManager.persistAndFlush(testBeer);

        // Create test orders
        testOrder1 = BeerOrder.builder()
                .customerRef("CUSTOMER-123")
                .paymentAmount(new BigDecimal("25.98"))
                .status("PENDING")
                .build();

        testOrder2 = BeerOrder.builder()
                .customerRef("CUSTOMER-123")
                .paymentAmount(new BigDecimal("15.99"))
                .status("CONFIRMED")
                .build();

        testOrder3 = BeerOrder.builder()
                .customerRef("CUSTOMER-456")
                .paymentAmount(new BigDecimal("30.00"))
                .status("PENDING")
                .build();

        // Create order lines
        BeerOrderLine orderLine1 = BeerOrderLine.builder()
                .beer(testBeer)
                .orderQuantity(2)
                .quantityAllocated(0)
                .status("PENDING")
                .build();

        BeerOrderLine orderLine2 = BeerOrderLine.builder()
                .beer(testBeer)
                .orderQuantity(1)
                .quantityAllocated(1)
                .status("ALLOCATED")
                .build();

        BeerOrderLine orderLine3 = BeerOrderLine.builder()
                .beer(testBeer)
                .orderQuantity(3)
                .quantityAllocated(0)
                .status("PENDING")
                .build();

        // Add order lines to orders
        testOrder1.addBeerOrderLine(orderLine1);
        testOrder2.addBeerOrderLine(orderLine2);
        testOrder3.addBeerOrderLine(orderLine3);

        // Persist orders
        entityManager.persistAndFlush(testOrder1);
        entityManager.persistAndFlush(testOrder2);
        entityManager.persistAndFlush(testOrder3);
        entityManager.clear();
    }

    @Test
    void findByCustomerRef_ShouldReturnOrdersForCustomer() {
        // When
        List<BeerOrder> orders = beerOrderRepository.findByCustomerRef("CUSTOMER-123");

        // Then
        assertThat(orders).hasSize(2);
        assertThat(orders).extracting(BeerOrder::getCustomerRef)
                .containsOnly("CUSTOMER-123");
        assertThat(orders).extracting(BeerOrder::getStatus)
                .containsExactlyInAnyOrder("PENDING", "CONFIRMED");
    }

    @Test
    void findByCustomerRef_WithNonExistentCustomer_ShouldReturnEmptyList() {
        // When
        List<BeerOrder> orders = beerOrderRepository.findByCustomerRef("NON-EXISTENT");

        // Then
        assertThat(orders).isEmpty();
    }

    @Test
    void findByStatus_ShouldReturnOrdersWithStatus() {
        // When
        List<BeerOrder> pendingOrders = beerOrderRepository.findByStatus("PENDING");

        // Then
        assertThat(pendingOrders).hasSize(2);
        assertThat(pendingOrders).extracting(BeerOrder::getStatus)
                .containsOnly("PENDING");
        assertThat(pendingOrders).extracting(BeerOrder::getCustomerRef)
                .containsExactlyInAnyOrder("CUSTOMER-123", "CUSTOMER-456");
    }

    @Test
    void findByStatus_WithNonExistentStatus_ShouldReturnEmptyList() {
        // When
        List<BeerOrder> orders = beerOrderRepository.findByStatus("NON-EXISTENT");

        // Then
        assertThat(orders).isEmpty();
    }

    @Test
    void findByCustomerRefAndStatus_ShouldReturnMatchingOrders() {
        // When
        List<BeerOrder> orders = beerOrderRepository.findByCustomerRefAndStatus("CUSTOMER-123", "PENDING");

        // Then
        assertThat(orders).hasSize(1);
        BeerOrder order = orders.getFirst();
        assertThat(order.getCustomerRef()).isEqualTo("CUSTOMER-123");
        assertThat(order.getStatus()).isEqualTo("PENDING");
    }

    @Test
    void findByCustomerRefAndStatus_WithNoMatches_ShouldReturnEmptyList() {
        // When
        List<BeerOrder> orders = beerOrderRepository.findByCustomerRefAndStatus("CUSTOMER-456", "CONFIRMED");

        // Then
        assertThat(orders).isEmpty();
    }

    @Test
    void findAllWithOrderLines_ShouldReturnOrdersWithOrderLines() {
        // When
        List<BeerOrder> orders = beerOrderRepository.findAllWithOrderLines();

        // Then
        assertThat(orders).hasSize(3);
        
        // Verify that order lines are loaded (no lazy loading exception)
        for (BeerOrder order : orders) {
            assertThat(order.getBeerOrderLines()).isNotEmpty();
            assertThat(order.getBeerOrderLines()).hasSize(1);
            
            BeerOrderLine orderLine = order.getBeerOrderLines().iterator().next();
            assertThat(orderLine.getBeer()).isNotNull();
            assertThat(orderLine.getBeer().getBeerName()).isEqualTo("Test Beer");
        }
    }

    @Test
    void findByIdWithOrderLines_WhenOrderExists_ShouldReturnOrderWithOrderLines() {
        // Given
        Integer orderId = testOrder1.getId();

        // When
        BeerOrder order = beerOrderRepository.findByIdWithOrderLines(orderId);

        // Then
        assertThat(order).isNotNull();
        assertThat(order.getId()).isEqualTo(orderId);
        assertThat(order.getCustomerRef()).isEqualTo("CUSTOMER-123");
        assertThat(order.getBeerOrderLines()).hasSize(1);
        
        BeerOrderLine orderLine = order.getBeerOrderLines().iterator().next();
        assertThat(orderLine.getBeer()).isNotNull();
        assertThat(orderLine.getBeer().getBeerName()).isEqualTo("Test Beer");
        assertThat(orderLine.getOrderQuantity()).isEqualTo(2);
    }

    @Test
    void findByIdWithOrderLines_WhenOrderNotExists_ShouldReturnNull() {
        // When
        BeerOrder order = beerOrderRepository.findByIdWithOrderLines(999);

        // Then
        assertThat(order).isNull();
    }

    @Test
    void save_ShouldPersistBeerOrder() {
        // Given
        BeerOrder newOrder = BeerOrder.builder()
                .customerRef("NEW-CUSTOMER")
                .paymentAmount(new BigDecimal("50.00"))
                .status("PENDING")
                .build();

        BeerOrderLine newOrderLine = BeerOrderLine.builder()
                .beer(testBeer)
                .orderQuantity(5)
                .quantityAllocated(0)
                .status("PENDING")
                .build();

        newOrder.addBeerOrderLine(newOrderLine);

        // When
        BeerOrder savedOrder = beerOrderRepository.save(newOrder);

        // Then
        assertThat(savedOrder.getId()).isNotNull();
        assertThat(savedOrder.getCustomerRef()).isEqualTo("NEW-CUSTOMER");
        assertThat(savedOrder.getPaymentAmount()).isEqualTo(new BigDecimal("50.00"));
        assertThat(savedOrder.getBeerOrderLines()).hasSize(1);

        // Verify persistence
        entityManager.flush();
        entityManager.clear();

        BeerOrder retrievedOrder = beerOrderRepository.findById(savedOrder.getId()).orElse(null);
        assertThat(retrievedOrder).isNotNull();
        assertThat(retrievedOrder.getCustomerRef()).isEqualTo("NEW-CUSTOMER");
    }

    @Test
    void delete_ShouldRemoveBeerOrderAndOrderLines() {
        // Given
        Integer orderId = testOrder1.getId();
        assertThat(beerOrderRepository.findById(orderId)).isPresent();

        // When
        beerOrderRepository.deleteById(orderId);
        entityManager.flush();

        // Then
        assertThat(beerOrderRepository.findById(orderId)).isEmpty();
    }

    @Test
    void findAll_ShouldReturnAllOrders() {
        // When
        List<BeerOrder> orders = beerOrderRepository.findAll();

        // Then
        assertThat(orders).hasSize(3);
        assertThat(orders).extracting(BeerOrder::getCustomerRef)
                .containsExactlyInAnyOrder("CUSTOMER-123", "CUSTOMER-123", "CUSTOMER-456");
    }

    @Test
    void existsById_ShouldReturnTrueForExistingOrder() {
        // Given
        Integer orderId = testOrder1.getId();

        // When
        boolean exists = beerOrderRepository.existsById(orderId);

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    void existsById_ShouldReturnFalseForNonExistentOrder() {
        // When
        boolean exists = beerOrderRepository.existsById(999);

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    void cascadeOperations_ShouldWorkCorrectly() {
        // Given
        BeerOrder newOrder = BeerOrder.builder()
                .customerRef("CASCADE-TEST")
                .paymentAmount(new BigDecimal("100.00"))
                .status("PENDING")
                .build();

        BeerOrderLine orderLine1 = BeerOrderLine.builder()
                .beer(testBeer)
                .orderQuantity(2)
                .quantityAllocated(0)
                .status("PENDING")
                .build();

        BeerOrderLine orderLine2 = BeerOrderLine.builder()
                .beer(testBeer)
                .orderQuantity(3)
                .quantityAllocated(0)
                .status("PENDING")
                .build();

        newOrder.addBeerOrderLine(orderLine1);
        newOrder.addBeerOrderLine(orderLine2);

        // When
        BeerOrder savedOrder = beerOrderRepository.save(newOrder);
        entityManager.flush();
        entityManager.clear();

        // Then
        BeerOrder retrievedOrder = beerOrderRepository.findByIdWithOrderLines(savedOrder.getId());
        assertThat(retrievedOrder).isNotNull();
        assertThat(retrievedOrder.getBeerOrderLines()).hasSize(2);

        // Test cascade delete
        beerOrderRepository.deleteById(savedOrder.getId());
        entityManager.flush();

        assertThat(beerOrderRepository.findById(savedOrder.getId())).isEmpty();
    }
}