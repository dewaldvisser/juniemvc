package guru.springframework.juniemvc.controllers;

import guru.springframework.juniemvc.models.BeerDto;
import guru.springframework.juniemvc.services.BeerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Beer operations
 */
@RestController
@RequestMapping("/api/v1/beers")
public class BeerController {

    private final BeerService beerService;

    public BeerController(BeerService beerService) {
        this.beerService = beerService;
    }

    /**
     * Get all beers
     * @return List of all beers
     */
    @GetMapping
    public ResponseEntity<List<BeerDto>> getAllBeers() {
        return new ResponseEntity<>(beerService.getAllBeers(), HttpStatus.OK);
    }

    /**
     * Get a beer by its ID
     * @param id the beer ID
     * @return ResponseEntity with the beer if found, or NOT_FOUND status
     */
    @GetMapping("/{id}")
    public ResponseEntity<BeerDto> getBeerById(@PathVariable Integer id) {
        return beerService.getBeerById(id)
                .map(beerDto -> new ResponseEntity<>(beerDto, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Create a new beer
     * @param beerDto the beer to create
     * @return ResponseEntity with the created beer and CREATED status
     */
    @PostMapping
    public ResponseEntity<BeerDto> createBeer(@Valid @RequestBody BeerDto beerDto) {
        BeerDto savedBeerDto = beerService.saveBeer(beerDto);
        return new ResponseEntity<>(savedBeerDto, HttpStatus.CREATED);
    }

    /**
     * Update an existing beer
     * @param id the beer ID to update
     * @param beerDto the updated beer data
     * @return ResponseEntity with the updated beer if found, or NOT_FOUND status
     */
    @PutMapping("/{id}")
    public ResponseEntity<BeerDto> updateBeer(@PathVariable Integer id, @Valid @RequestBody BeerDto beerDto) {
        return beerService.getBeerById(id)
                .map(existingBeerDto -> {
                    // Create a new BeerDto with the updated values and the existing ID
                    BeerDto updatedBeerDto = new BeerDto(
                            id,
                            beerDto.version(),
                            beerDto.beerName(),
                            beerDto.beerStyle(),
                            beerDto.upc(),
                            beerDto.quantityOnHand(),
                            beerDto.price(),
                            beerDto.createdDate(),
                            beerDto.updatedDate()
                    );

                    BeerDto savedBeerDto = beerService.saveBeer(updatedBeerDto);
                    return new ResponseEntity<>(savedBeerDto, HttpStatus.OK);
                })
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Delete a beer by its ID
     * @param id the beer ID to delete
     * @return ResponseEntity with NO_CONTENT status
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBeer(@PathVariable Integer id) {
        beerService.deleteBeerById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
