package guru.springframework.juniemvc.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import guru.springframework.juniemvc.models.BeerDto;
import guru.springframework.juniemvc.services.BeerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class BeerControllerTest {

    MockMvc mockMvc;

    ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    BeerService beerService;

    @InjectMocks
    BeerController beerController;

    BeerDto testBeerDto;
    List<BeerDto> testBeerDtos;

    @BeforeEach
    void setUp() {
        // Initialize MockMvc with validation support
        mockMvc = MockMvcBuilders
                .standaloneSetup(beerController)
                .setControllerAdvice(new ControllerExceptionHandler())
                .build();

        // Configure ObjectMapper to handle Java 8 date/time
        objectMapper.findAndRegisterModules();

        LocalDateTime now = LocalDateTime.now();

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

        BeerDto testBeerDto2 = new BeerDto(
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
    void testGetAllBeers() throws Exception {
        given(beerService.getAllBeers()).willReturn(testBeerDtos);

        mockMvc.perform(get("/api/v1/beers")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].beerName", is("Test Beer")))
                .andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[1].beerName", is("Another Beer")));
    }

    @Test
    void testGetBeerById() throws Exception {
        given(beerService.getBeerById(1)).willReturn(Optional.of(testBeerDto));

        mockMvc.perform(get("/api/v1/beers/1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.beerName", is("Test Beer")));
    }

    @Test
    void testGetBeerByIdNotFound() throws Exception {
        given(beerService.getBeerById(999)).willReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/beers/999")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateBeer() throws Exception {
        LocalDateTime now = LocalDateTime.now();

        BeerDto beerDtoToCreate = new BeerDto(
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

        given(beerService.saveBeer(any(BeerDto.class))).willReturn(savedBeerDto);

        mockMvc.perform(post("/api/v1/beers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(beerDtoToCreate)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(3)))
                .andExpect(jsonPath("$.beerName", is("New Beer")));
    }

    @Test
    void testCreateBeerValidationError() throws Exception {
        BeerDto invalidBeerDto = new BeerDto(
                null,
                null,
                "", // Invalid: empty beer name
                "Lager",
                "111222",
                50,
                new BigDecimal("9.99"),
                null,
                null
        );

        mockMvc.perform(post("/api/v1/beers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidBeerDto)))
                .andExpect(status().isBadRequest())
                .andExpect(result -> {
                    Exception exception = result.getResolvedException();
                    assert exception instanceof MethodArgumentNotValidException;
                });
    }

    @Test
    void testUpdateBeer() throws Exception {
        LocalDateTime now = LocalDateTime.now();

        BeerDto beerDtoToUpdate = new BeerDto(
                null,
                null,
                "Updated Beer",
                "IPA",
                "123456",
                120,
                new BigDecimal("13.99"),
                null,
                null
        );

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

        given(beerService.getBeerById(1)).willReturn(Optional.of(testBeerDto));
        given(beerService.saveBeer(any(BeerDto.class))).willReturn(updatedBeerDto);

        mockMvc.perform(put("/api/v1/beers/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(beerDtoToUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.beerName", is("Updated Beer")));
    }

    @Test
    void testUpdateBeerValidationError() throws Exception {
        BeerDto invalidBeerDto = new BeerDto(
                null,
                null,
                "Updated Beer",
                "IPA",
                "123456",
                -10, // Invalid: negative quantity
                new BigDecimal("13.99"),
                null,
                null
        );

        mockMvc.perform(put("/api/v1/beers/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidBeerDto)))
                .andExpect(status().isBadRequest())
                .andExpect(result -> {
                    Exception exception = result.getResolvedException();
                    assert exception instanceof MethodArgumentNotValidException;
                });
    }

    @Test
    void testUpdateBeerNotFound() throws Exception {
        BeerDto beerDtoToUpdate = new BeerDto(
                null,
                null,
                "Updated Beer",
                "IPA",
                "123456",
                120,
                new BigDecimal("13.99"),
                null,
                null
        );

        given(beerService.getBeerById(999)).willReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/beers/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(beerDtoToUpdate)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteBeer() throws Exception {
        mockMvc.perform(delete("/api/v1/beers/1"))
                .andExpect(status().isNoContent());

        verify(beerService).deleteBeerById(1);
    }
}
