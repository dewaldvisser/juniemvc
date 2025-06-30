package guru.springframework.juniemvc.repositories;

import guru.springframework.juniemvc.entities.Beer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class BeerRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    BeerRepository beerRepository;

    private Beer testBeer1;
    private Beer testBeer2;

    @BeforeEach
    void setUp() {
        // Clear any existing data
        beerRepository.deleteAll();
        entityManager.flush();
        entityManager.clear();

        // Create test data
        testBeer1 = Beer.builder()
                .beerName("Test IPA")
                .beerStyle("IPA")
                .upc("123456789")
                .price(new BigDecimal("12.99"))
                .quantityOnHand(100)
                .build();

        testBeer2 = Beer.builder()
                .beerName("Test Stout")
                .beerStyle("Stout")
                .upc("987654321")
                .price(new BigDecimal("15.99"))
                .quantityOnHand(50)
                .build();
    }

    @Test
    void testSaveBeer() {
        // Given
        Beer beer = Beer.builder()
                .beerName("Test Beer")
                .beerStyle("IPA")
                .upc("123456")
                .price(new BigDecimal("12.99"))
                .quantityOnHand(100)
                .build();

        // When
        Beer savedBeer = beerRepository.save(beer);

        // Then
        assertThat(savedBeer).isNotNull();
        assertThat(savedBeer.getId()).isNotNull();
    }

    @Test
    void testGetBeerById() {
        // Given
        Beer beer = Beer.builder()
                .beerName("Test Beer")
                .beerStyle("IPA")
                .upc("123456")
                .price(new BigDecimal("12.99"))
                .quantityOnHand(100)
                .build();
        Beer savedBeer = beerRepository.save(beer);

        // When
        Optional<Beer> fetchedBeerOptional = beerRepository.findById(savedBeer.getId());

        // Then
        assertThat(fetchedBeerOptional).isPresent();
        Beer fetchedBeer = fetchedBeerOptional.get();
        assertThat(fetchedBeer.getBeerName()).isEqualTo("Test Beer");
    }

    @Test
    void testUpdateBeer() {
        // Given
        Beer beer = Beer.builder()
                .beerName("Original Name")
                .beerStyle("IPA")
                .upc("123456")
                .price(new BigDecimal("12.99"))
                .quantityOnHand(100)
                .build();
        Beer savedBeer = beerRepository.save(beer);

        // When
        savedBeer.setBeerName("Updated Name");
        Beer updatedBeer = beerRepository.save(savedBeer);

        // Then
        assertThat(updatedBeer.getBeerName()).isEqualTo("Updated Name");
    }

    @Test
    void testDeleteBeer() {
        // Given
        Beer beer = Beer.builder()
                .beerName("Delete Me")
                .beerStyle("IPA")
                .upc("123456")
                .price(new BigDecimal("12.99"))
                .quantityOnHand(100)
                .build();
        Beer savedBeer = beerRepository.save(beer);

        // When
        beerRepository.deleteById(savedBeer.getId());
        Optional<Beer> deletedBeer = beerRepository.findById(savedBeer.getId());

        // Then
        assertThat(deletedBeer).isEmpty();
    }

    @Test
    void testListBeers() {
        // Given
        beerRepository.deleteAll(); // Clear any existing data
        Beer beer1 = Beer.builder()
                .beerName("Beer 1")
                .beerStyle("IPA")
                .upc("123456")
                .price(new BigDecimal("12.99"))
                .quantityOnHand(100)
                .build();
        Beer beer2 = Beer.builder()
                .beerName("Beer 2")
                .beerStyle("Stout")
                .upc("654321")
                .price(new BigDecimal("14.99"))
                .quantityOnHand(200)
                .build();
        beerRepository.saveAll(List.of(beer1, beer2));

        // When
        List<Beer> beers = beerRepository.findAll();

        // Then
        assertThat(beers).hasSize(2);
    }

    // Enhanced comprehensive test scenarios

    @Test
    void testSaveBeer_WithTimestamps_ShouldAutoGenerateTimestamps() {
        // Given
        Beer beer = Beer.builder()
                .beerName("Timestamp Test Beer")
                .beerStyle("Lager")
                .upc("TIMESTAMP123")
                .price(new BigDecimal("10.99"))
                .quantityOnHand(75)
                .build();

        // When
        Beer savedBeer = beerRepository.save(beer);
        entityManager.flush();

        // Then
        assertThat(savedBeer.getCreatedDate()).isNotNull();
        assertThat(savedBeer.getUpdateDate()).isNotNull();
        assertThat(savedBeer.getVersion()).isEqualTo(0); // JPA version starts at 0
    }

    @Test
    void testUpdateBeer_ShouldUpdateTimestampAndVersion() throws InterruptedException {
        // Given
        Beer savedBeer = beerRepository.save(testBeer1);
        entityManager.flush();
        LocalDateTime originalUpdateDate = savedBeer.getUpdateDate();
        Integer originalVersion = savedBeer.getVersion();

        // Small delay to ensure timestamp difference
        Thread.sleep(10);

        // When
        savedBeer.setBeerName("Updated Name");
        Beer updatedBeer = beerRepository.save(savedBeer);
        entityManager.flush();

        // Then
        assertThat(updatedBeer.getUpdateDate()).isAfter(originalUpdateDate);
        assertThat(updatedBeer.getVersion()).isGreaterThan(originalVersion);
        assertThat(updatedBeer.getBeerName()).isEqualTo("Updated Name");
    }

    @Test
    void testSaveBeer_WithNullRequiredFields_ShouldSaveSuccessfully() {
        // Given - Beer entity allows null fields since no validation constraints are defined
        Beer beerWithNullName = Beer.builder()
                .beerName(null) // Null field is allowed
                .beerStyle("IPA")
                .upc("123456")
                .price(new BigDecimal("12.99"))
                .quantityOnHand(100)
                .build();

        // When
        Beer savedBeer = beerRepository.save(beerWithNullName);
        entityManager.flush();

        // Then
        assertThat(savedBeer).isNotNull();
        assertThat(savedBeer.getId()).isNotNull();
        assertThat(savedBeer.getBeerName()).isNull();
        assertThat(savedBeer.getBeerStyle()).isEqualTo("IPA");
    }

    @Test
    void testSaveBeer_WithZeroPrice_ShouldSaveSuccessfully() {
        // Given
        Beer beerWithZeroPrice = Beer.builder()
                .beerName("Free Beer")
                .beerStyle("Light")
                .upc("FREE123")
                .price(BigDecimal.ZERO)
                .quantityOnHand(1000)
                .build();

        // When
        Beer savedBeer = beerRepository.save(beerWithZeroPrice);

        // Then
        assertThat(savedBeer).isNotNull();
        assertThat(savedBeer.getPrice()).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void testSaveBeer_WithNegativeQuantity_ShouldSaveSuccessfully() {
        // Given
        Beer beerWithNegativeQuantity = Beer.builder()
                .beerName("Backordered Beer")
                .beerStyle("IPA")
                .upc("BACKORDER123")
                .price(new BigDecimal("15.99"))
                .quantityOnHand(-5) // Negative quantity (backorder scenario)
                .build();

        // When
        Beer savedBeer = beerRepository.save(beerWithNegativeQuantity);

        // Then
        assertThat(savedBeer).isNotNull();
        assertThat(savedBeer.getQuantityOnHand()).isEqualTo(-5);
    }

    @Test
    void testFindById_WithNonExistentId_ShouldReturnEmpty() {
        // When
        Optional<Beer> result = beerRepository.findById(999);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void testExistsById_ShouldReturnCorrectResult() {
        // Given
        Beer savedBeer = beerRepository.save(testBeer1);

        // When & Then
        assertThat(beerRepository.existsById(savedBeer.getId())).isTrue();
        assertThat(beerRepository.existsById(999)).isFalse();
    }

    @Test
    void testCount_ShouldReturnCorrectCount() {
        // Given
        beerRepository.saveAll(List.of(testBeer1, testBeer2));

        // When
        long count = beerRepository.count();

        // Then
        assertThat(count).isEqualTo(2);
    }

    @Test
    void testDeleteAll_ShouldRemoveAllBeers() {
        // Given
        beerRepository.saveAll(List.of(testBeer1, testBeer2));
        assertThat(beerRepository.count()).isEqualTo(2);

        // When
        beerRepository.deleteAll();

        // Then
        assertThat(beerRepository.count()).isEqualTo(0);
        assertThat(beerRepository.findAll()).isEmpty();
    }

    @Test
    void testSaveAll_ShouldSaveMultipleBeers() {
        // Given
        List<Beer> beersToSave = List.of(testBeer1, testBeer2);

        // When
        List<Beer> savedBeers = beerRepository.saveAll(beersToSave);

        // Then
        assertThat(savedBeers).hasSize(2);
        assertThat(savedBeers).allMatch(beer -> beer.getId() != null);
    }

    @Test
    void testFindAllById_ShouldReturnMatchingBeers() {
        // Given
        Beer savedBeer1 = beerRepository.save(testBeer1);
        Beer savedBeer2 = beerRepository.save(testBeer2);
        List<Integer> ids = List.of(savedBeer1.getId(), savedBeer2.getId());

        // When
        List<Beer> foundBeers = beerRepository.findAllById(ids);

        // Then
        assertThat(foundBeers).hasSize(2);
        assertThat(foundBeers).extracting(Beer::getId).containsExactlyInAnyOrder(savedBeer1.getId(), savedBeer2.getId());
    }

    @Test
    void testSaveBeer_WithLongStrings_ShouldHandleCorrectly() {
        // Given
        String longName = "A".repeat(255); // Assuming reasonable varchar limit
        String longStyle = "B".repeat(100);
        String longUpc = "1".repeat(50);

        Beer beerWithLongStrings = Beer.builder()
                .beerName(longName)
                .beerStyle(longStyle)
                .upc(longUpc)
                .price(new BigDecimal("12.99"))
                .quantityOnHand(100)
                .build();

        // When
        Beer savedBeer = beerRepository.save(beerWithLongStrings);

        // Then
        assertThat(savedBeer).isNotNull();
        assertThat(savedBeer.getBeerName()).isEqualTo(longName);
        assertThat(savedBeer.getBeerStyle()).isEqualTo(longStyle);
        assertThat(savedBeer.getUpc()).isEqualTo(longUpc);
    }

    @Test
    void testSaveBeer_WithSpecialCharacters_ShouldHandleCorrectly() {
        // Given
        Beer beerWithSpecialChars = Beer.builder()
                .beerName("Bière Spéciale & Co. (2024)")
                .beerStyle("Spëcial Stÿle")
                .upc("UPC-123/456")
                .price(new BigDecimal("19.99"))
                .quantityOnHand(25)
                .build();

        // When
        Beer savedBeer = beerRepository.save(beerWithSpecialChars);

        // Then
        assertThat(savedBeer).isNotNull();
        assertThat(savedBeer.getBeerName()).isEqualTo("Bière Spéciale & Co. (2024)");
        assertThat(savedBeer.getBeerStyle()).isEqualTo("Spëcial Stÿle");
    }

    @Test
    void testSaveBeer_WithVeryHighPrecisionPrice_ShouldHandleCorrectly() {
        // Given
        Beer beerWithPrecisePrice = Beer.builder()
                .beerName("Precision Price Beer")
                .beerStyle("Premium")
                .upc("PRECISE123")
                .price(new BigDecimal("99.99")) // Testing decimal precision
                .quantityOnHand(10)
                .build();

        // When
        Beer savedBeer = beerRepository.save(beerWithPrecisePrice);

        // Then
        assertThat(savedBeer).isNotNull();
        assertThat(savedBeer.getPrice()).isEqualTo(new BigDecimal("99.99"));
    }

    @Test
    void testDeleteById_WithNonExistentId_ShouldNotThrowException() {
        // When & Then - Should not throw exception
        beerRepository.deleteById(999);

        // Verify no side effects
        assertThat(beerRepository.count()).isEqualTo(0);
    }

    @Test
    void testOptimisticLocking_ShouldManageVersionCorrectly() {
        // Given
        Beer savedBeer = beerRepository.save(testBeer1);
        entityManager.flush();

        // Then - Initial version should be set
        assertThat(savedBeer.getVersion()).isNotNull();
        assertThat(savedBeer.getVersion()).isEqualTo(0);

        // When - Update the beer
        savedBeer.setBeerName("Updated Name");
        Beer updatedBeer = beerRepository.save(savedBeer);
        entityManager.flush();

        // Then - Version should be incremented and name updated
        assertThat(updatedBeer.getVersion()).isEqualTo(1);
        assertThat(updatedBeer.getBeerName()).isEqualTo("Updated Name");
    }

    @Test
    void testBeerPersistence_ShouldMaintainDataIntegrity() {
        // Given
        Beer beer = Beer.builder()
                .beerName("Integrity Test Beer")
                .beerStyle("Test Style")
                .upc("INTEGRITY123")
                .price(new BigDecimal("13.50"))
                .quantityOnHand(42)
                .build();

        // When
        Beer savedBeer = beerRepository.save(beer);
        entityManager.flush();
        entityManager.clear(); // Clear persistence context

        // Then
        Beer retrievedBeer = beerRepository.findById(savedBeer.getId()).orElseThrow();
        assertThat(retrievedBeer.getBeerName()).isEqualTo("Integrity Test Beer");
        assertThat(retrievedBeer.getBeerStyle()).isEqualTo("Test Style");
        assertThat(retrievedBeer.getUpc()).isEqualTo("INTEGRITY123");
        assertThat(retrievedBeer.getPrice()).isEqualTo(new BigDecimal("13.50"));
        assertThat(retrievedBeer.getQuantityOnHand()).isEqualTo(42);
        assertThat(retrievedBeer.getCreatedDate()).isNotNull();
        assertThat(retrievedBeer.getUpdateDate()).isNotNull();
        assertThat(retrievedBeer.getVersion()).isNotNull();
    }
}
