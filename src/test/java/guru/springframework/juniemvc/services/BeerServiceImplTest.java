package guru.springframework.juniemvc.services;

import guru.springframework.juniemvc.entities.Beer;
import guru.springframework.juniemvc.mappers.BeerMapper;
import guru.springframework.juniemvc.models.BeerDto;
import guru.springframework.juniemvc.repositories.BeerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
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
                .updateDate(now)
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
                .updateDate(now)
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
                .updateDate(now)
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
                .updateDate(now)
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
        verify(beerMapper, times(1)).beerDtoToBeer(any(BeerDto.class));
        verify(beerRepository, times(1)).save(any(Beer.class));
        verify(beerMapper, times(1)).beerToBeerDto(any(Beer.class));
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
