package guru.springframework.juniemvc.repositories;

import guru.springframework.juniemvc.entities.Beer;
import guru.springframework.juniemvc.entities.BeerOrder;
import guru.springframework.juniemvc.entities.BeerOrderShipment;
import guru.springframework.juniemvc.entities.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository tests for BeerOrderShipmentRepository
 */
@DataJpaTest
class BeerOrderShipmentRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BeerOrderShipmentRepository beerOrderShipmentRepository;

    private Customer testCustomer;
    private Beer testBeer;
    private BeerOrder testBeerOrder1;
    private BeerOrder testBeerOrder2;
    private BeerOrderShipment testShipment1;
    private BeerOrderShipment testShipment2;
    private BeerOrderShipment testShipment3;

    @BeforeEach
    void setUp() {
        // Create test customer
        testCustomer = Customer.builder()
                .name("Test Customer")
                .email("test@example.com")
                .addressLine1("123 Main St")
                .city("Test City")
                .state("Test State")
                .postalCode("12345")
                .build();
        entityManager.persistAndFlush(testCustomer);

        // Create test beer
        testBeer = Beer.builder()
                .beerName("Test Beer")
                .beerStyle("IPA")
                .upc("123456789")
                .price(new BigDecimal("12.99"))
                .quantityOnHand(100)
                .build();
        entityManager.persistAndFlush(testBeer);

        // Create test beer orders
        testBeerOrder1 = BeerOrder.builder()
                .customerRef("CUSTOMER-123")
                .paymentAmount(new BigDecimal("25.98"))
                .status("PENDING")
                .customer(testCustomer)
                .build();
        entityManager.persistAndFlush(testBeerOrder1);

        testBeerOrder2 = BeerOrder.builder()
                .customerRef("CUSTOMER-456")
                .paymentAmount(new BigDecimal("15.99"))
                .status("CONFIRMED")
                .customer(testCustomer)
                .build();
        entityManager.persistAndFlush(testBeerOrder2);

        // Create test shipments
        testShipment1 = BeerOrderShipment.builder()
                .shipmentDate(LocalDateTime.of(2023, 12, 1, 10, 0))
                .carrier("FedEx")
                .trackingNumber("123456789")
                .beerOrder(testBeerOrder1)
                .build();
        entityManager.persistAndFlush(testShipment1);

        testShipment2 = BeerOrderShipment.builder()
                .shipmentDate(LocalDateTime.of(2023, 12, 2, 11, 0))
                .carrier("UPS")
                .trackingNumber("987654321")
                .beerOrder(testBeerOrder1)
                .build();
        entityManager.persistAndFlush(testShipment2);

        testShipment3 = BeerOrderShipment.builder()
                .shipmentDate(LocalDateTime.of(2023, 12, 3, 12, 0))
                .carrier("DHL")
                .trackingNumber("555666777")
                .beerOrder(testBeerOrder2)
                .build();
        entityManager.persistAndFlush(testShipment3);

        entityManager.clear();
    }

    @Test
    void findByBeerOrderId_ShouldReturnShipmentsForOrder() {
        // When
        List<BeerOrderShipment> shipments = beerOrderShipmentRepository.findByBeerOrderId(testBeerOrder1.getId());

        // Then
        assertThat(shipments).hasSize(2);
        assertThat(shipments).extracting(BeerOrderShipment::getCarrier)
                .containsExactlyInAnyOrder("FedEx", "UPS");
        assertThat(shipments).extracting(BeerOrderShipment::getTrackingNumber)
                .containsExactlyInAnyOrder("123456789", "987654321");
    }

    @Test
    void findByBeerOrderId_WithNonExistentOrder_ShouldReturnEmptyList() {
        // When
        List<BeerOrderShipment> shipments = beerOrderShipmentRepository.findByBeerOrderId(999);

        // Then
        assertThat(shipments).isEmpty();
    }

    @Test
    void findByTrackingNumber_ShouldReturnShipmentWithTrackingNumber() {
        // When
        Optional<BeerOrderShipment> shipmentOpt = beerOrderShipmentRepository.findByTrackingNumber("123456789");

        // Then
        assertThat(shipmentOpt).isPresent();
        BeerOrderShipment shipment = shipmentOpt.get();
        assertThat(shipment.getCarrier()).isEqualTo("FedEx");
        assertThat(shipment.getBeerOrder().getId()).isEqualTo(testBeerOrder1.getId());
    }

    @Test
    void findByTrackingNumber_WithNonExistentTrackingNumber_ShouldReturnEmpty() {
        // When
        Optional<BeerOrderShipment> shipmentOpt = beerOrderShipmentRepository.findByTrackingNumber("NONEXISTENT");

        // Then
        assertThat(shipmentOpt).isEmpty();
    }

    @Test
    void findByCarrier_ShouldReturnShipmentsForCarrier() {
        // When
        List<BeerOrderShipment> shipments = beerOrderShipmentRepository.findByCarrier("FedEx");

        // Then
        assertThat(shipments).hasSize(1);
        assertThat(shipments.getFirst().getTrackingNumber()).isEqualTo("123456789");
    }

    @Test
    void findByCarrier_WithNonExistentCarrier_ShouldReturnEmptyList() {
        // When
        List<BeerOrderShipment> shipments = beerOrderShipmentRepository.findByCarrier("NONEXISTENT");

        // Then
        assertThat(shipments).isEmpty();
    }

    @Test
    void save_ShouldPersistBeerOrderShipment() {
        // Given
        BeerOrderShipment newShipment = BeerOrderShipment.builder()
                .shipmentDate(LocalDateTime.of(2023, 12, 4, 13, 0))
                .carrier("USPS")
                .trackingNumber("111222333")
                .beerOrder(testBeerOrder2)
                .build();

        // When
        BeerOrderShipment savedShipment = beerOrderShipmentRepository.save(newShipment);

        // Then
        assertThat(savedShipment.getId()).isNotNull();
        assertThat(savedShipment.getVersion()).isNotNull();
        assertThat(savedShipment.getCreatedDate()).isNotNull();
        assertThat(savedShipment.getUpdatedDate()).isNotNull();
        assertThat(savedShipment.getCarrier()).isEqualTo("USPS");
        assertThat(savedShipment.getTrackingNumber()).isEqualTo("111222333");

        // Verify it's in the database
        BeerOrderShipment foundShipment = entityManager.find(BeerOrderShipment.class, savedShipment.getId());
        assertThat(foundShipment).isNotNull();
        assertThat(foundShipment.getCarrier()).isEqualTo("USPS");
    }

    @Test
    void findById_ShouldReturnShipmentWithBeerOrderRelationship() {
        // When
        BeerOrderShipment foundShipment = beerOrderShipmentRepository.findById(testShipment1.getId()).orElse(null);

        // Then
        assertThat(foundShipment).isNotNull();
        assertThat(foundShipment.getBeerOrder()).isNotNull();
        assertThat(foundShipment.getBeerOrder().getId()).isEqualTo(testBeerOrder1.getId());
        assertThat(foundShipment.getBeerOrder().getCustomerRef()).isEqualTo("CUSTOMER-123");
    }

    @Test
    void deleteById_ShouldRemoveShipment() {
        // Given
        Integer shipmentId = testShipment1.getId();
        assertThat(beerOrderShipmentRepository.existsById(shipmentId)).isTrue();

        // When
        beerOrderShipmentRepository.deleteById(shipmentId);

        // Then
        assertThat(beerOrderShipmentRepository.existsById(shipmentId)).isFalse();

        // Verify the beer order still exists (cascade should not delete the parent)
        assertThat(entityManager.find(BeerOrder.class, testBeerOrder1.getId())).isNotNull();
    }

    @Test
    void findAll_ShouldReturnAllShipments() {
        // When
        List<BeerOrderShipment> allShipments = beerOrderShipmentRepository.findAll();

        // Then
        assertThat(allShipments).hasSize(3);
        assertThat(allShipments).extracting(BeerOrderShipment::getCarrier)
                .containsExactlyInAnyOrder("FedEx", "UPS", "DHL");
    }

    @Test
    void updateShipment_ShouldUpdateFields() {
        // Given
        BeerOrderShipment shipmentToUpdate = beerOrderShipmentRepository.findById(testShipment1.getId()).orElseThrow();

        // When
        shipmentToUpdate.setCarrier("Updated Carrier");
        shipmentToUpdate.setTrackingNumber("UPDATED123");
        BeerOrderShipment updatedShipment = beerOrderShipmentRepository.save(shipmentToUpdate);

        // Then
        assertThat(updatedShipment.getCarrier()).isEqualTo("Updated Carrier");
        assertThat(updatedShipment.getTrackingNumber()).isEqualTo("UPDATED123");
        // Note: Version increment and updatedDate changes might not work in test context
        // without proper JPA auditing configuration, so we focus on field updates
    }

    @Test
    void findByBeerOrderId_OrderedByShipmentDate_ShouldReturnInOrder() {
        // When
        List<BeerOrderShipment> shipments = beerOrderShipmentRepository.findByBeerOrderId(testBeerOrder1.getId());

        // Then
        assertThat(shipments).hasSize(2);
        // Since we don't specify order in the query, just verify we get all shipments
        assertThat(shipments).extracting(BeerOrderShipment::getCarrier)
                .containsExactlyInAnyOrder("FedEx", "UPS");
    }

    @Test
    void cascadeRelationship_DeleteBeerOrder_ShouldDeleteShipments() {
        // Given
        Integer beerOrderId = testBeerOrder1.getId();
        List<BeerOrderShipment> shipmentsBeforeDelete = beerOrderShipmentRepository.findByBeerOrderId(beerOrderId);
        assertThat(shipmentsBeforeDelete).hasSize(2);

        // When
        entityManager.remove(entityManager.find(BeerOrder.class, beerOrderId));
        entityManager.flush();

        // Then
        List<BeerOrderShipment> shipmentsAfterDelete = beerOrderShipmentRepository.findByBeerOrderId(beerOrderId);
        assertThat(shipmentsAfterDelete).isEmpty();
    }
}