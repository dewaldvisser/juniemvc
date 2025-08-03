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
 * Repository tests for BeerOrderLineRepository
 */
@DataJpaTest
class BeerOrderLineRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BeerOrderLineRepository beerOrderLineRepository;

    private Beer testBeer1;
    private Beer testBeer2;
    private BeerOrder testOrder1;
    private BeerOrder testOrder2;
    private BeerOrderLine orderLine1;
    private BeerOrderLine orderLine2;
    private BeerOrderLine orderLine3;
    private BeerOrderLine orderLine4;

    @BeforeEach
    void setUp() {
        // Create test beers
        testBeer1 = Beer.builder()
                .beerName("Test Beer 1")
                .beerStyle("IPA")
                .upc("123456789")
                .quantityOnHand(100)
                .price(new BigDecimal("12.99"))
                .build();

        testBeer2 = Beer.builder()
                .beerName("Test Beer 2")
                .beerStyle("Lager")
                .upc("987654321")
                .quantityOnHand(50)
                .price(new BigDecimal("9.99"))
                .build();

        entityManager.persistAndFlush(testBeer1);
        entityManager.persistAndFlush(testBeer2);

        // Create test orders
        testOrder1 = BeerOrder.builder()
                .customerRef("CUSTOMER-123")
                .paymentAmount(new BigDecimal("50.00"))
                .status("PENDING")
                .build();

        testOrder2 = BeerOrder.builder()
                .customerRef("CUSTOMER-456")
                .paymentAmount(new BigDecimal("30.00"))
                .status("CONFIRMED")
                .build();

        entityManager.persistAndFlush(testOrder1);
        entityManager.persistAndFlush(testOrder2);

        // Create test order lines
        orderLine1 = BeerOrderLine.builder()
                .beerOrder(testOrder1)
                .beer(testBeer1)
                .orderQuantity(2)
                .quantityAllocated(0)
                .status("PENDING")
                .build();

        orderLine2 = BeerOrderLine.builder()
                .beerOrder(testOrder1)
                .beer(testBeer2)
                .orderQuantity(3)
                .quantityAllocated(2)
                .status("ALLOCATED")
                .build();

        orderLine3 = BeerOrderLine.builder()
                .beerOrder(testOrder2)
                .beer(testBeer1)
                .orderQuantity(1)
                .quantityAllocated(1)
                .status("SHIPPED")
                .build();

        orderLine4 = BeerOrderLine.builder()
                .beerOrder(testOrder2)
                .beer(testBeer2)
                .orderQuantity(5)
                .quantityAllocated(0)
                .status("PENDING")
                .build();

        entityManager.persistAndFlush(orderLine1);
        entityManager.persistAndFlush(orderLine2);
        entityManager.persistAndFlush(orderLine3);
        entityManager.persistAndFlush(orderLine4);
        entityManager.clear();
    }

    @Test
    void findByBeerOrderId_ShouldReturnOrderLinesForOrder() {
        // When
        List<BeerOrderLine> orderLines = beerOrderLineRepository.findByBeerOrderId(testOrder1.getId());

        // Then
        assertThat(orderLines).hasSize(2);
        assertThat(orderLines).extracting(line -> line.getBeerOrder().getId())
                .containsOnly(testOrder1.getId());
        assertThat(orderLines).extracting(BeerOrderLine::getOrderQuantity)
                .containsExactlyInAnyOrder(2, 3);
    }

    @Test
    void findByBeerOrderId_WithNonExistentOrder_ShouldReturnEmptyList() {
        // When
        List<BeerOrderLine> orderLines = beerOrderLineRepository.findByBeerOrderId(999);

        // Then
        assertThat(orderLines).isEmpty();
    }

    @Test
    void findByBeerId_ShouldReturnOrderLinesForBeer() {
        // When
        List<BeerOrderLine> orderLines = beerOrderLineRepository.findByBeerId(testBeer1.getId());

        // Then
        assertThat(orderLines).hasSize(2);
        assertThat(orderLines).extracting(line -> line.getBeer().getId())
                .containsOnly(testBeer1.getId());
        assertThat(orderLines).extracting(BeerOrderLine::getOrderQuantity)
                .containsExactlyInAnyOrder(2, 1);
    }

    @Test
    void findByBeerId_WithNonExistentBeer_ShouldReturnEmptyList() {
        // When
        List<BeerOrderLine> orderLines = beerOrderLineRepository.findByBeerId(999);

        // Then
        assertThat(orderLines).isEmpty();
    }

    @Test
    void findByStatus_ShouldReturnOrderLinesWithStatus() {
        // When
        List<BeerOrderLine> pendingLines = beerOrderLineRepository.findByStatus("PENDING");

        // Then
        assertThat(pendingLines).hasSize(2);
        assertThat(pendingLines).extracting(BeerOrderLine::getStatus)
                .containsOnly("PENDING");
        assertThat(pendingLines).extracting(BeerOrderLine::getOrderQuantity)
                .containsExactlyInAnyOrder(2, 5);
    }

    @Test
    void findByStatus_WithNonExistentStatus_ShouldReturnEmptyList() {
        // When
        List<BeerOrderLine> orderLines = beerOrderLineRepository.findByStatus("NON-EXISTENT");

        // Then
        assertThat(orderLines).isEmpty();
    }

    @Test
    void findByBeerOrderIdWithBeer_ShouldReturnOrderLinesWithBeerDetails() {
        // When
        List<BeerOrderLine> orderLines = beerOrderLineRepository.findByBeerOrderIdWithBeer(testOrder1.getId());

        // Then
        assertThat(orderLines).hasSize(2);

        // Verify that beer details are loaded (no lazy loading exception)
        for (BeerOrderLine orderLine : orderLines) {
            assertThat(orderLine.getBeer()).isNotNull();
            assertThat(orderLine.getBeer().getBeerName()).isNotNull();
            assertThat(orderLine.getBeer().getPrice()).isNotNull();
        }

        // Verify specific beer details
        assertThat(orderLines).extracting(line -> line.getBeer().getBeerName())
                .containsExactlyInAnyOrder("Test Beer 1", "Test Beer 2");
    }

    @Test
    void findByBeerOrderIdWithBeer_WithNonExistentOrder_ShouldReturnEmptyList() {
        // When
        List<BeerOrderLine> orderLines = beerOrderLineRepository.findByBeerOrderIdWithBeer(999);

        // Then
        assertThat(orderLines).isEmpty();
    }

    @Test
    void findLinesNeedingAllocation_ShouldReturnUnallocatedLines() {
        // When
        List<BeerOrderLine> needingAllocation = beerOrderLineRepository.findLinesNeedingAllocation();

        // Then
        assertThat(needingAllocation).hasSize(3);

        // Verify that these lines have quantity allocated < order quantity
        for (BeerOrderLine line : needingAllocation) {
            assertThat(line.getQuantityAllocated()).isLessThan(line.getOrderQuantity());
        }

        assertThat(needingAllocation).extracting(BeerOrderLine::getOrderQuantity)
                .containsExactlyInAnyOrder(2, 3, 5);
        assertThat(needingAllocation).extracting(BeerOrderLine::getQuantityAllocated)
                .containsExactlyInAnyOrder(0, 2, 0);
    }

    @Test
    void save_ShouldPersistBeerOrderLine() {
        // Given
        BeerOrderLine newOrderLine = BeerOrderLine.builder()
                .beerOrder(testOrder1)
                .beer(testBeer1)
                .orderQuantity(10)
                .quantityAllocated(0)
                .status("PENDING")
                .build();

        // When
        BeerOrderLine savedOrderLine = beerOrderLineRepository.save(newOrderLine);

        // Then
        assertThat(savedOrderLine.getId()).isNotNull();
        assertThat(savedOrderLine.getOrderQuantity()).isEqualTo(10);
        assertThat(savedOrderLine.getQuantityAllocated()).isEqualTo(0);
        assertThat(savedOrderLine.getStatus()).isEqualTo("PENDING");

        // Verify persistence
        entityManager.flush();
        entityManager.clear();

        BeerOrderLine retrievedOrderLine = beerOrderLineRepository.findById(savedOrderLine.getId()).orElse(null);
        assertThat(retrievedOrderLine).isNotNull();
        assertThat(retrievedOrderLine.getOrderQuantity()).isEqualTo(10);
    }

    @Test
    void delete_ShouldRemoveBeerOrderLine() {
        // Given
        Integer orderLineId = orderLine1.getId();
        assertThat(beerOrderLineRepository.findById(orderLineId)).isPresent();

        // When
        beerOrderLineRepository.deleteById(orderLineId);
        entityManager.flush();

        // Then
        assertThat(beerOrderLineRepository.findById(orderLineId)).isEmpty();
    }

    @Test
    void findAll_ShouldReturnAllOrderLines() {
        // When
        List<BeerOrderLine> orderLines = beerOrderLineRepository.findAll();

        // Then
        assertThat(orderLines).hasSize(4);
        assertThat(orderLines).extracting(BeerOrderLine::getStatus)
                .containsExactlyInAnyOrder("PENDING", "ALLOCATED", "SHIPPED", "PENDING");
    }

    @Test
    void existsById_ShouldReturnTrueForExistingOrderLine() {
        // Given
        Integer orderLineId = orderLine1.getId();

        // When
        boolean exists = beerOrderLineRepository.existsById(orderLineId);

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    void existsById_ShouldReturnFalseForNonExistentOrderLine() {
        // When
        boolean exists = beerOrderLineRepository.existsById(999);

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    void updateOrderLine_ShouldModifyExistingOrderLine() {
        // Given
        Integer orderLineId = orderLine1.getId();
        BeerOrderLine existingOrderLine = beerOrderLineRepository.findById(orderLineId).orElseThrow();

        // When
        existingOrderLine.setQuantityAllocated(2);
        existingOrderLine.setStatus("ALLOCATED");
        BeerOrderLine updatedOrderLine = beerOrderLineRepository.save(existingOrderLine);
        entityManager.flush();
        entityManager.clear();

        // Then
        BeerOrderLine retrievedOrderLine = beerOrderLineRepository.findById(orderLineId).orElseThrow();
        assertThat(retrievedOrderLine.getQuantityAllocated()).isEqualTo(2);
        assertThat(retrievedOrderLine.getStatus()).isEqualTo("ALLOCATED");
        assertThat(retrievedOrderLine.getOrderQuantity()).isEqualTo(2); // Should remain unchanged
    }

    @Test
    void relationshipIntegrity_ShouldMaintainProperRelationships() {
        // When
        BeerOrderLine retrievedOrderLine = beerOrderLineRepository.findById(orderLine1.getId()).orElseThrow();

        // Then
        assertThat(retrievedOrderLine.getBeerOrder()).isNotNull();
        assertThat(retrievedOrderLine.getBeerOrder().getId()).isEqualTo(testOrder1.getId());
        assertThat(retrievedOrderLine.getBeerOrder().getCustomerRef()).isEqualTo("CUSTOMER-123");

        assertThat(retrievedOrderLine.getBeer()).isNotNull();
        assertThat(retrievedOrderLine.getBeer().getId()).isEqualTo(testBeer1.getId());
        assertThat(retrievedOrderLine.getBeer().getBeerName()).isEqualTo("Test Beer 1");
    }

    @Test
    void complexQuery_ShouldWorkWithMultipleConditions() {
        // When - Find all pending order lines for a specific beer
        List<BeerOrderLine> pendingLinesForBeer1 = beerOrderLineRepository.findByBeerId(testBeer1.getId())
                .stream()
                .filter(line -> "PENDING".equals(line.getStatus()))
                .toList();

        // Then
        assertThat(pendingLinesForBeer1).hasSize(1);
        BeerOrderLine line = pendingLinesForBeer1.getFirst();
        assertThat(line.getBeer().getId()).isEqualTo(testBeer1.getId());
        assertThat(line.getStatus()).isEqualTo("PENDING");
        assertThat(line.getOrderQuantity()).isEqualTo(2);
    }

    @Test
    void allocationScenario_ShouldTrackAllocationCorrectly() {
        // Given - Create a scenario where we partially allocate an order line
        BeerOrderLine partiallyAllocatedLine = BeerOrderLine.builder()
                .beerOrder(testOrder1)
                .beer(testBeer1)
                .orderQuantity(10)
                .quantityAllocated(7)
                .status("ALLOCATED")
                .build();

        entityManager.persistAndFlush(partiallyAllocatedLine);
        entityManager.clear();

        // When
        List<BeerOrderLine> needingAllocation = beerOrderLineRepository.findLinesNeedingAllocation();

        // Then - Should include the partially allocated line
        assertThat(needingAllocation).hasSize(4); // 3 original + 1 new

        boolean foundPartiallyAllocated = needingAllocation.stream()
                .anyMatch(line -> line.getOrderQuantity() == 10 && line.getQuantityAllocated() == 7);
        assertThat(foundPartiallyAllocated).isTrue();
    }
}
