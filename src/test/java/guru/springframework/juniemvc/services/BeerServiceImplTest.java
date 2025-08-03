package guru.springframework.juniemvc.services;

import guru.springframework.juniemvc.entities.Beer;
import guru.springframework.juniemvc.exceptions.BeerNotFoundException;
import guru.springframework.juniemvc.mappers.BeerMapper;
import guru.springframework.juniemvc.models.BeerDto;
import guru.springframework.juniemvc.repositories.BeerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BeerServiceImplTest {

    @Mock
    BeerRepository beerRepository;

    @Mock
    BeerMapper beerMapper;

    @InjectMocks
    BeerServiceImpl beerService;

    Beer testBeer;
    Beer testBeer2;
    List<Beer> testBeers;

    BeerDto testBeerDto;
    BeerDto testBeerDto2;
    List<BeerDto> testBeerDtos;

    @BeforeEach
    void setUp() {
        LocalDateTime now = LocalDateTime.now();

        // Set up test entities
        testBeer = Beer.builder()
                .id(1)
                .version(1)
                .beerName("Test Beer")
                .beerStyle("IPA")
                .upc("123456")
                .price(new BigDecimal("12.99"))
                .quantityOnHand(100)
                .createdDate(now)
                .updatedDate(now)
                .build();

        testBeer2 = Beer.builder()
                .id(2)
                .version(1)
                .beerName("Another Beer")
                .beerStyle("Stout")
                .upc("654321")
                .price(new BigDecimal("14.99"))
                .quantityOnHand(200)
                .createdDate(now)
                .updatedDate(now)
                .build();

        testBeers = Arrays.asList(testBeer, testBeer2);

        // Set up test DTOs
        testBeerDto = new BeerDto(
                1,
                1,
                "Test Beer",
                "IPA",
                "123456",
                100,
                new BigDecimal("12.99"),
                now,
                now
        );

        testBeerDto2 = new BeerDto(
                2,
                1,
                "Another Beer",
                "Stout",
                "654321",
                200,
                new BigDecimal("14.99"),
                now,
                now
        );

        testBeerDtos = Arrays.asList(testBeerDto, testBeerDto2);
    }

    @Test
    void testGetAllBeers() {
        // Given
        given(beerRepository.findAll()).willReturn(testBeers);
        given(beerMapper.beerToBeerDto(testBeer)).willReturn(testBeerDto);
        given(beerMapper.beerToBeerDto(testBeer2)).willReturn(testBeerDto2);

        // When
        List<BeerDto> beerDtos = beerService.getAllBeers();

        // Then
        assertThat(beerDtos).hasSize(2);
        assertThat(beerDtos.get(0).beerName()).isEqualTo("Test Beer");
        assertThat(beerDtos.get(1).beerName()).isEqualTo("Another Beer");
        verify(beerRepository, times(1)).findAll();
        verify(beerMapper, times(2)).beerToBeerDto(any(Beer.class));
    }

    @Test
    void testGetBeerById() {
        // Given
        given(beerRepository.findById(1)).willReturn(Optional.of(testBeer));
        given(beerMapper.beerToBeerDto(testBeer)).willReturn(testBeerDto);

        // When
        Optional<BeerDto> beerDtoOptional = beerService.getBeerById(1);

        // Then
        assertThat(beerDtoOptional).isPresent();
        assertThat(beerDtoOptional.get().id()).isEqualTo(1);
        assertThat(beerDtoOptional.get().beerName()).isEqualTo("Test Beer");
        verify(beerRepository, times(1)).findById(1);
        verify(beerMapper, times(1)).beerToBeerDto(any(Beer.class));
    }

    @Test
    void testGetBeerByIdNotFound() {
        // Given
        given(beerRepository.findById(999)).willReturn(Optional.empty());

        // When
        Optional<BeerDto> beerDtoOptional = beerService.getBeerById(999);

        // Then
        assertThat(beerDtoOptional).isEmpty();
        verify(beerRepository, times(1)).findById(999);
    }

    @Test
    void testSaveBeer() {
        // Given
        LocalDateTime now = LocalDateTime.now();

        BeerDto beerDtoToSave = new BeerDto(
                null,
                null,
                "New Beer",
                "Lager",
                "111222",
                50,
                new BigDecimal("9.99"),
                null,
                null
        );

        Beer beerToSave = Beer.builder()
                .beerName("New Beer")
                .beerStyle("Lager")
                .upc("111222")
                .price(new BigDecimal("9.99"))
                .quantityOnHand(50)
                .build();

        Beer savedBeer = Beer.builder()
                .id(3)
                .version(1)
                .beerName("New Beer")
                .beerStyle("Lager")
                .upc("111222")
                .price(new BigDecimal("9.99"))
                .quantityOnHand(50)
                .createdDate(now)
                .updatedDate(now)
                .build();

        BeerDto savedBeerDto = new BeerDto(
                3,
                1,
                "New Beer",
                "Lager",
                "111222",
                50,
                new BigDecimal("9.99"),
                now,
                now
        );

        given(beerMapper.beerDtoToBeer(beerDtoToSave)).willReturn(beerToSave);
        given(beerRepository.save(any(Beer.class))).willReturn(savedBeer);
        given(beerMapper.beerToBeerDto(savedBeer)).willReturn(savedBeerDto);

        // When
        BeerDto result = beerService.saveBeer(beerDtoToSave);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(3);
        assertThat(result.beerName()).isEqualTo("New Beer");
        verify(beerMapper, times(1)).beerDtoToBeer(any(BeerDto.class));
        verify(beerRepository, times(1)).save(any(Beer.class));
        verify(beerMapper, times(1)).beerToBeerDto(any(Beer.class));
    }

    @Test
    void testUpdateBeer() {
        // Given
        LocalDateTime now = LocalDateTime.now();

        BeerDto beerDtoToUpdate = new BeerDto(
                1,
                1,
                "Updated Beer",
                "IPA",
                "123456",
                120,
                new BigDecimal("13.99"),
                now,
                now
        );

        Beer beerToUpdate = Beer.builder()
                .beerName("Updated Beer")
                .beerStyle("IPA")
                .upc("123456")
                .price(new BigDecimal("13.99"))
                .quantityOnHand(120)
                .build();

        Beer updatedBeer = Beer.builder()
                .id(1)
                .version(2)
                .beerName("Updated Beer")
                .beerStyle("IPA")
                .upc("123456")
                .price(new BigDecimal("13.99"))
                .quantityOnHand(120)
                .createdDate(now)
                .updatedDate(now)
                .build();

        BeerDto updatedBeerDto = new BeerDto(
                1,
                2,
                "Updated Beer",
                "IPA",
                "123456",
                120,
                new BigDecimal("13.99"),
                now,
                now
        );

        given(beerRepository.existsById(1)).willReturn(true);
        given(beerMapper.beerDtoToBeer(beerDtoToUpdate)).willReturn(beerToUpdate);
        given(beerRepository.save(any(Beer.class))).willReturn(updatedBeer);
        given(beerMapper.beerToBeerDto(updatedBeer)).willReturn(updatedBeerDto);

        // When
        BeerDto result = beerService.saveBeer(beerDtoToUpdate);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1);
        assertThat(result.beerName()).isEqualTo("Updated Beer");
        assertThat(result.version()).isEqualTo(2); // Version should be incremented
        verify(beerRepository).existsById(1);
        verify(beerMapper, times(1)).beerDtoToBeer(any(BeerDto.class));
        verify(beerRepository, times(1)).save(any(Beer.class));
        verify(beerMapper, times(1)).beerToBeerDto(any(Beer.class));
    }

    @Test
    void testDeleteBeerById() {
        // Given
        Integer beerId = 1;
        given(beerRepository.existsById(beerId)).willReturn(true);

        // When
        beerService.deleteBeerById(beerId);

        // Then
        verify(beerRepository).existsById(beerId);
        verify(beerRepository, times(1)).deleteById(beerId);
    }

    // Enhanced tests for business logic validation
    @Test
    void testSaveBeer_WithEmptyBeerName_ShouldThrowException() {
        // Given
        BeerDto invalidBeerDto = new BeerDto(
                null, null, "", "IPA", "123456", 100, 
                new BigDecimal("12.99"), null, null
        );

        // When & Then
        assertThatThrownBy(() -> beerService.saveBeer(invalidBeerDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Beer name cannot be empty");
    }

    @Test
    void testSaveBeer_WithEmptyBeerStyle_ShouldThrowException() {
        // Given
        BeerDto invalidBeerDto = new BeerDto(
                null, null, "Test Beer", "", "123456", 100, 
                new BigDecimal("12.99"), null, null
        );

        // When & Then
        assertThatThrownBy(() -> beerService.saveBeer(invalidBeerDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Beer style cannot be empty");
    }

    @Test
    void testSaveBeer_WithNegativePrice_ShouldThrowException() {
        // Given
        BeerDto invalidBeerDto = new BeerDto(
                null, null, "Test Beer", "IPA", "123456", 100, 
                new BigDecimal("-1.00"), null, null
        );

        // When & Then
        assertThatThrownBy(() -> beerService.saveBeer(invalidBeerDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Beer price must be greater than zero");
    }

    @Test
    void testSaveBeer_WithNegativeQuantity_ShouldThrowException() {
        // Given
        BeerDto invalidBeerDto = new BeerDto(
                null, null, "Test Beer", "IPA", "123456", -10, 
                new BigDecimal("12.99"), null, null
        );

        // When & Then
        assertThatThrownBy(() -> beerService.saveBeer(invalidBeerDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Quantity on hand cannot be negative");
    }

    @Test
    void testUpdateBeer_WithNonExistentId_ShouldThrowException() {
        // Given
        BeerDto beerDtoWithId = new BeerDto(
                999, 1, "Test Beer", "IPA", "123456", 100, 
                new BigDecimal("12.99"), null, null
        );

        given(beerRepository.existsById(999)).willReturn(false);

        // When & Then
        assertThatThrownBy(() -> beerService.saveBeer(beerDtoWithId))
                .isInstanceOf(BeerNotFoundException.class)
                .hasMessageContaining("Beer not found with id: 999");
    }

    @Test
    void testDeleteBeer_WithNonExistentId_ShouldThrowException() {
        // Given
        given(beerRepository.existsById(999)).willReturn(false);

        // When & Then
        assertThatThrownBy(() -> beerService.deleteBeerById(999))
                .isInstanceOf(BeerNotFoundException.class)
                .hasMessageContaining("Beer not found with id: 999");
    }

    @Test
    void testSaveBeer_WithValidUpdate_ShouldVerifyExistence() {
        // Given
        BeerDto beerDtoWithId = new BeerDto(
                1, 1, "Updated Beer", "IPA", "123456", 100, 
                new BigDecimal("12.99"), null, null
        );

        Beer mappedBeer = Beer.builder()
                .beerName("Updated Beer")
                .beerStyle("IPA")
                .upc("123456")
                .price(new BigDecimal("12.99"))
                .quantityOnHand(100)
                .build();

        Beer savedBeer = Beer.builder()
                .id(1)
                .version(2)
                .beerName("Updated Beer")
                .beerStyle("IPA")
                .upc("123456")
                .price(new BigDecimal("12.99"))
                .quantityOnHand(100)
                .build();

        BeerDto savedBeerDto = new BeerDto(
                1, 2, "Updated Beer", "IPA", "123456", 100, 
                new BigDecimal("12.99"), null, null
        );

        given(beerRepository.existsById(1)).willReturn(true);
        given(beerMapper.beerDtoToBeer(beerDtoWithId)).willReturn(mappedBeer);
        given(beerRepository.save(any(Beer.class))).willReturn(savedBeer);
        given(beerMapper.beerToBeerDto(savedBeer)).willReturn(savedBeerDto);

        // When
        BeerDto result = beerService.saveBeer(beerDtoWithId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1);
        verify(beerRepository).existsById(1);
        verify(beerRepository).save(any(Beer.class));
    }

    @Test
    void testDeleteBeer_WithValidId_ShouldVerifyExistence() {
        // Given
        given(beerRepository.existsById(1)).willReturn(true);

        // When
        beerService.deleteBeerById(1);

        // Then
        verify(beerRepository).existsById(1);
        verify(beerRepository).deleteById(1);
    }
}

/**
 * Integration tests for BeerServiceImpl with transaction testing
 */
@SpringBootTest
@Transactional
@Rollback
class BeerServiceImplTransactionTest {

    @Autowired
    private BeerService beerService;

    @Autowired
    private BeerRepository beerRepository;

    @Test
    void testTransactionalBehavior_SaveBeer() {
        System.out.println("[DEBUG_LOG] Starting transaction test for saveBeer");

        // Given
        BeerDto newBeerDto = new BeerDto(
                null, null, "Transaction Test Beer", "IPA", "TX123456", 50,
                new BigDecimal("15.99"), null, null
        );

        // When
        BeerDto savedBeer = beerService.saveBeer(newBeerDto);

        // Then
        assertThat(savedBeer).isNotNull();
        assertThat(savedBeer.id()).isNotNull();
        assertThat(savedBeer.beerName()).isEqualTo("Transaction Test Beer");

        // Verify the beer exists in the database within the transaction
        Optional<Beer> foundBeer = beerRepository.findById(savedBeer.id());
        assertThat(foundBeer).isPresent();
        assertThat(foundBeer.get().getBeerName()).isEqualTo("Transaction Test Beer");

        System.out.println("[DEBUG_LOG] Transaction test completed successfully");
    }

    @Test
    void testTransactionalBehavior_UpdateBeer() {
        System.out.println("[DEBUG_LOG] Starting transaction test for updateBeer");

        // Given - First create a beer
        BeerDto newBeerDto = new BeerDto(
                null, null, "Original Beer", "Lager", "UP123456", 30,
                new BigDecimal("10.99"), null, null
        );

        BeerDto savedBeer = beerService.saveBeer(newBeerDto);

        // When - Update the beer
        BeerDto updateDto = new BeerDto(
                savedBeer.id(), savedBeer.version(), "Updated Beer", "Lager", "UP123456", 35,
                new BigDecimal("11.99"), null, null
        );

        BeerDto updatedBeer = beerService.saveBeer(updateDto);

        // Then
        assertThat(updatedBeer).isNotNull();
        assertThat(updatedBeer.id()).isEqualTo(savedBeer.id());
        assertThat(updatedBeer.beerName()).isEqualTo("Updated Beer");
        assertThat(updatedBeer.price()).isEqualTo(new BigDecimal("11.99"));
        assertThat(updatedBeer.quantityOnHand()).isEqualTo(35);

        // Verify the update persisted
        Optional<Beer> foundBeer = beerRepository.findById(updatedBeer.id());
        assertThat(foundBeer).isPresent();
        assertThat(foundBeer.get().getBeerName()).isEqualTo("Updated Beer");
        assertThat(foundBeer.get().getPrice()).isEqualTo(new BigDecimal("11.99"));

        System.out.println("[DEBUG_LOG] Update transaction test completed successfully");
    }

    @Test
    void testTransactionalBehavior_DeleteBeer() {
        System.out.println("[DEBUG_LOG] Starting transaction test for deleteBeer");

        // Given - First create a beer
        BeerDto newBeerDto = new BeerDto(
                null, null, "Beer to Delete", "Stout", "DEL123456", 25,
                new BigDecimal("13.99"), null, null
        );

        BeerDto savedBeer = beerService.saveBeer(newBeerDto);
        Integer beerId = savedBeer.id();

        // Verify it exists
        assertThat(beerRepository.findById(beerId)).isPresent();

        // When - Delete the beer
        beerService.deleteBeerById(beerId);

        // Then - Verify it's deleted
        assertThat(beerRepository.findById(beerId)).isEmpty();

        System.out.println("[DEBUG_LOG] Delete transaction test completed successfully");
    }

    @Test
    void testReadOnlyTransaction_GetAllBeers() {
        System.out.println("[DEBUG_LOG] Starting read-only transaction test");

        // Given - Create some test data
        BeerDto beer1 = new BeerDto(
                null, null, "Read Test Beer 1", "IPA", "RT123456", 40,
                new BigDecimal("12.99"), null, null
        );
        BeerDto beer2 = new BeerDto(
                null, null, "Read Test Beer 2", "Lager", "RT654321", 60,
                new BigDecimal("9.99"), null, null
        );

        beerService.saveBeer(beer1);
        beerService.saveBeer(beer2);

        // When - Read all beers (this should use @Transactional(readOnly = true))
        List<BeerDto> allBeers = beerService.getAllBeers();

        // Then
        assertThat(allBeers).isNotEmpty();
        assertThat(allBeers.size()).isGreaterThanOrEqualTo(2);

        boolean foundBeer1 = allBeers.stream()
                .anyMatch(beer -> "Read Test Beer 1".equals(beer.beerName()));
        boolean foundBeer2 = allBeers.stream()
                .anyMatch(beer -> "Read Test Beer 2".equals(beer.beerName()));

        assertThat(foundBeer1).isTrue();
        assertThat(foundBeer2).isTrue();

        System.out.println("[DEBUG_LOG] Read-only transaction test completed successfully");
    }

    @Test
    void testBusinessLogicValidation_InTransaction() {
        System.out.println("[DEBUG_LOG] Starting business logic validation in transaction");

        // Test that business logic validation works within transactions
        BeerDto invalidBeer = new BeerDto(
                null, null, "", "IPA", "INVALID", 100,
                new BigDecimal("12.99"), null, null
        );

        // When & Then
        assertThatThrownBy(() -> beerService.saveBeer(invalidBeer))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Beer name cannot be empty");

        System.out.println("[DEBUG_LOG] Business logic validation test completed successfully");
    }
}
