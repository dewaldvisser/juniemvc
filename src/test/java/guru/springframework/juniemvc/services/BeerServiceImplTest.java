package guru.springframework.juniemvc.services;

import guru.springframework.juniemvc.entities.Beer;
import guru.springframework.juniemvc.repositories.BeerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BeerServiceImplTest {

    @Mock
    BeerRepository beerRepository;

    @InjectMocks
    BeerServiceImpl beerService;

    Beer testBeer;
    List<Beer> testBeers;

    @BeforeEach
    void setUp() {
        testBeer = Beer.builder()
                .id(1)
                .beerName("Test Beer")
                .beerStyle("IPA")
                .upc("123456")
                .price(new BigDecimal("12.99"))
                .quantityOnHand(100)
                .build();

        Beer testBeer2 = Beer.builder()
                .id(2)
                .beerName("Another Beer")
                .beerStyle("Stout")
                .upc("654321")
                .price(new BigDecimal("14.99"))
                .quantityOnHand(200)
                .build();

        testBeers = Arrays.asList(testBeer, testBeer2);
    }

    @Test
    void testGetAllBeers() {
        // Given
        given(beerRepository.findAll()).willReturn(testBeers);

        // When
        List<Beer> beers = beerService.getAllBeers();

        // Then
        assertThat(beers).hasSize(2);
        assertThat(beers.get(0).getBeerName()).isEqualTo("Test Beer");
        assertThat(beers.get(1).getBeerName()).isEqualTo("Another Beer");
        verify(beerRepository, times(1)).findAll();
    }

    @Test
    void testGetBeerById() {
        // Given
        given(beerRepository.findById(1)).willReturn(Optional.of(testBeer));

        // When
        Optional<Beer> beerOptional = beerService.getBeerById(1);

        // Then
        assertThat(beerOptional).isPresent();
        assertThat(beerOptional.get().getId()).isEqualTo(1);
        assertThat(beerOptional.get().getBeerName()).isEqualTo("Test Beer");
        verify(beerRepository, times(1)).findById(1);
    }

    @Test
    void testGetBeerByIdNotFound() {
        // Given
        given(beerRepository.findById(999)).willReturn(Optional.empty());

        // When
        Optional<Beer> beerOptional = beerService.getBeerById(999);

        // Then
        assertThat(beerOptional).isEmpty();
        verify(beerRepository, times(1)).findById(999);
    }

    @Test
    void testSaveBeer() {
        // Given
        Beer beerToSave = Beer.builder()
                .beerName("New Beer")
                .beerStyle("Lager")
                .upc("111222")
                .price(new BigDecimal("9.99"))
                .quantityOnHand(50)
                .build();

        Beer savedBeer = Beer.builder()
                .id(3)
                .beerName("New Beer")
                .beerStyle("Lager")
                .upc("111222")
                .price(new BigDecimal("9.99"))
                .quantityOnHand(50)
                .build();

        given(beerRepository.save(any(Beer.class))).willReturn(savedBeer);

        // When
        Beer result = beerService.saveBeer(beerToSave);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(3);
        assertThat(result.getBeerName()).isEqualTo("New Beer");
        verify(beerRepository, times(1)).save(any(Beer.class));
    }

    @Test
    void testUpdateBeer() {
        // Given
        Beer beerToUpdate = Beer.builder()
                .id(1)
                .beerName("Updated Beer")
                .beerStyle("IPA")
                .upc("123456")
                .price(new BigDecimal("13.99"))
                .quantityOnHand(120)
                .build();

        given(beerRepository.save(any(Beer.class))).willReturn(beerToUpdate);

        // When
        Beer result = beerService.saveBeer(beerToUpdate);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1);
        assertThat(result.getBeerName()).isEqualTo("Updated Beer");
        verify(beerRepository, times(1)).save(any(Beer.class));
    }

    @Test
    void testDeleteBeerById() {
        // Given
        Integer beerId = 1;

        // When
        beerService.deleteBeerById(beerId);

        // Then
        verify(beerRepository, times(1)).deleteById(beerId);
    }
}