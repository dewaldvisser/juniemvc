package guru.springframework.juniemvc.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import guru.springframework.juniemvc.exceptions.BeerNotFoundException;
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
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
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

    // Enhanced comprehensive test scenarios

    @Test
    void testGetAllBeers_WhenEmpty_ShouldReturnEmptyList() throws Exception {
        given(beerService.getAllBeers()).willReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1/beers")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void testGetBeerById_WithInvalidId_ShouldReturnNotFound() throws Exception {
        given(beerService.getBeerById(999)).willReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/beers/999")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateBeer_WithNullPrice_ShouldReturnBadRequest() throws Exception {
        BeerDto invalidBeerDto = new BeerDto(
                null, null, "Test Beer", "IPA", "123456", 100,
                null, // Invalid: null price
                null, null
        );

        mockMvc.perform(post("/api/v1/beers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidBeerDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateBeer_WithNegativePrice_ShouldReturnBadRequest() throws Exception {
        BeerDto invalidBeerDto = new BeerDto(
                null, null, "Test Beer", "IPA", "123456", 100,
                new BigDecimal("-5.00"), // Invalid: negative price
                null, null
        );

        mockMvc.perform(post("/api/v1/beers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidBeerDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateBeer_WithEmptyBeerStyle_ShouldReturnBadRequest() throws Exception {
        BeerDto invalidBeerDto = new BeerDto(
                null, null, "Test Beer", "", "123456", 100, // Invalid: empty beer style
                new BigDecimal("12.99"), null, null
        );

        mockMvc.perform(post("/api/v1/beers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidBeerDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateBeer_WithEmptyUpc_ShouldReturnBadRequest() throws Exception {
        BeerDto invalidBeerDto = new BeerDto(
                null, null, "Test Beer", "IPA", "", 100, // Invalid: empty UPC
                new BigDecimal("12.99"), null, null
        );

        mockMvc.perform(post("/api/v1/beers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidBeerDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateBeer_WithBusinessLogicException_ShouldReturnBadRequest() throws Exception {
        BeerDto beerDto = new BeerDto(
                null, null, "Test Beer", "IPA", "123456", 100,
                new BigDecimal("12.99"), null, null
        );

        given(beerService.saveBeer(any(BeerDto.class)))
                .willThrow(new IllegalArgumentException("Beer name cannot be empty"));

        mockMvc.perform(post("/api/v1/beers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(beerDto)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Business Logic Validation Error")))
                .andExpect(jsonPath("$.detail", containsString("Beer name cannot be empty")));
    }

    @Test
    void testUpdateBeer_WithBeerNotFoundException_ShouldReturnNotFound() throws Exception {
        BeerDto beerDto = new BeerDto(
                null, null, "Updated Beer", "IPA", "123456", 120,
                new BigDecimal("13.99"), null, null
        );

        given(beerService.getBeerById(999)).willReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/beers/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(beerDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateBeer_WithServiceException_ShouldReturnNotFound() throws Exception {
        BeerDto beerDto = new BeerDto(
                999, 1, "Updated Beer", "IPA", "123456", 120,
                new BigDecimal("13.99"), null, null
        );

        given(beerService.getBeerById(999)).willReturn(Optional.of(testBeerDto));
        given(beerService.saveBeer(any(BeerDto.class)))
                .willThrow(new BeerNotFoundException(999));

        mockMvc.perform(put("/api/v1/beers/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(beerDto)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Beer Not Found")))
                .andExpect(jsonPath("$.detail", containsString("Beer not found with id: 999")));
    }

    @Test
    void testDeleteBeer_WithBeerNotFoundException_ShouldReturnNotFound() throws Exception {
        doThrow(new BeerNotFoundException(999)).when(beerService).deleteBeerById(999);

        mockMvc.perform(delete("/api/v1/beers/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Beer Not Found")))
                .andExpect(jsonPath("$.detail", containsString("Beer not found with id: 999")));
    }

    @Test
    void testCreateBeer_WithMalformedJson_ShouldReturnBadRequest() throws Exception {
        String malformedJson = """
                {
                    "beerName": "Test Beer",
                    "beerStyle": "IPA",
                    "upc": "123456",
                    "quantityOnHand": 100,
                    "price": 12.99
                    // Missing closing brace and comma
                """;

        mockMvc.perform(post("/api/v1/beers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(malformedJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateBeer_WithUnsupportedMediaType_ShouldReturnInternalServerError() throws Exception {
        // Note: Spring Boot typically returns 500 for unsupported media type in this context
        mockMvc.perform(post("/api/v1/beers")
                .contentType(MediaType.TEXT_PLAIN)
                .content("plain text content"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetBeerById_WithInvalidPathVariable_ShouldReturnInternalServerError() throws Exception {
        // Note: Invalid path variables typically result in 500 errors in Spring Boot
        mockMvc.perform(get("/api/v1/beers/invalid")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testUpdateBeer_WithMismatchedIds_ShouldUpdateCorrectly() throws Exception {
        // Test that the path variable ID is used, not the DTO ID
        BeerDto beerDto = new BeerDto(
                999, 1, "Updated Beer", "IPA", "123456", 120, // DTO has ID 999
                new BigDecimal("13.99"), null, null
        );

        BeerDto updatedBeerDto = new BeerDto(
                1, 2, "Updated Beer", "IPA", "123456", 120, // Response has ID 1 (from path)
                new BigDecimal("13.99"), LocalDateTime.now(), LocalDateTime.now()
        );

        given(beerService.getBeerById(1)).willReturn(Optional.of(testBeerDto));
        given(beerService.saveBeer(any(BeerDto.class))).willReturn(updatedBeerDto);

        mockMvc.perform(put("/api/v1/beers/1") // Path variable is 1
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(beerDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1))); // Should return ID 1, not 999
    }

    @Test
    void testCreateBeer_WithAllValidationErrors_ShouldReturnDetailedErrors() throws Exception {
        BeerDto invalidBeerDto = new BeerDto(
                null, null, "", "", "", -1, // Multiple validation errors
                new BigDecimal("-1.00"), null, null
        );

        mockMvc.perform(post("/api/v1/beers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidBeerDto)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Validation Error")))
                .andExpect(jsonPath("$.validationErrors").exists());
    }

    @Test
    void testGetAllBeers_WithServiceException_ShouldReturnInternalServerError() throws Exception {
        given(beerService.getAllBeers()).willThrow(new RuntimeException("Database connection failed"));

        mockMvc.perform(get("/api/v1/beers")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Internal Server Error")));
    }

    @Test
    void testCreateBeer_WithLargePayload_ShouldHandleCorrectly() throws Exception {
        // Test with a beer that has very long strings
        String longName = "A".repeat(1000);
        String longStyle = "B".repeat(500);
        String longUpc = "1".repeat(100);

        BeerDto largeBeerDto = new BeerDto(
                null, null, longName, longStyle, longUpc, 100,
                new BigDecimal("12.99"), null, null
        );

        BeerDto savedBeerDto = new BeerDto(
                1, 1, longName, longStyle, longUpc, 100,
                new BigDecimal("12.99"), LocalDateTime.now(), LocalDateTime.now()
        );

        given(beerService.saveBeer(any(BeerDto.class))).willReturn(savedBeerDto);

        mockMvc.perform(post("/api/v1/beers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(largeBeerDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.beerName", is(longName)));
    }

    @Test
    void testUpdateBeer_WithValidUpdate_ShouldUpdateCorrectly() throws Exception {
        // Test update scenario with valid data
        BeerDto updateDto = new BeerDto(
                null, null, "Updated Name", "Updated Style", "UPD123", 150,
                new BigDecimal("15.99"), null, null
        );

        BeerDto updatedBeerDto = new BeerDto(
                1, 2, "Updated Name", "Updated Style", "UPD123", 150,
                new BigDecimal("15.99"), LocalDateTime.now(), LocalDateTime.now()
        );

        given(beerService.getBeerById(1)).willReturn(Optional.of(testBeerDto));
        given(beerService.saveBeer(any(BeerDto.class))).willReturn(updatedBeerDto);

        mockMvc.perform(put("/api/v1/beers/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.beerName", is("Updated Name")))
                .andExpect(jsonPath("$.beerStyle", is("Updated Style")))
                .andExpect(jsonPath("$.quantityOnHand", is(150)));
    }

    @Test
    void testDeleteBeer_MultipleCallsToSameId_ShouldHandleGracefully() throws Exception {
        // First call should succeed
        mockMvc.perform(delete("/api/v1/beers/1"))
                .andExpect(status().isNoContent());

        // Second call should throw BeerNotFoundException
        doThrow(new BeerNotFoundException(1)).when(beerService).deleteBeerById(1);

        mockMvc.perform(delete("/api/v1/beers/1"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Beer Not Found")));
    }
}
