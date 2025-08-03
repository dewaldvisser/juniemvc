package guru.springframework.juniemvc.services;

import guru.springframework.juniemvc.entities.Beer;
import guru.springframework.juniemvc.exceptions.BeerNotFoundException;
import guru.springframework.juniemvc.mappers.BeerMapper;
import guru.springframework.juniemvc.models.BeerDto;
import guru.springframework.juniemvc.repositories.BeerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of BeerService interface
 */
@Service
public class BeerServiceImpl implements BeerService {

    private final BeerRepository beerRepository;
    private final BeerMapper beerMapper;

    public BeerServiceImpl(BeerRepository beerRepository, BeerMapper beerMapper) {
        this.beerRepository = beerRepository;
        this.beerMapper = beerMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BeerDto> getAllBeers() {
        return beerRepository.findAll()
                .stream()
                .map(beerMapper::beerToBeerDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BeerDto> getBeerById(Integer id) {
        return beerRepository.findById(id)
                .map(beerMapper::beerToBeerDto);
    }

    @Override
    @Transactional
    public BeerDto saveBeer(BeerDto beerDto) {
        // Business logic validation
        validateBeerData(beerDto);

        Beer beer = beerMapper.beerDtoToBeer(beerDto);

        // If the DTO has an ID, verify the beer exists for updates
        if (beerDto.id() != null) {
            if (!beerRepository.existsById(beerDto.id())) {
                throw new BeerNotFoundException(beerDto.id());
            }
            beer.setId(beerDto.id());
        }

        Beer savedBeer = beerRepository.save(beer);
        return beerMapper.beerToBeerDto(savedBeer);
    }

    @Override
    @Transactional
    public void deleteBeerById(Integer id) {
        if (!beerRepository.existsById(id)) {
            throw new BeerNotFoundException(id);
        }
        beerRepository.deleteById(id);
    }

    /**
     * Validates beer data for business rules
     * @param beerDto the beer data to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateBeerData(BeerDto beerDto) {
        if (!StringUtils.hasText(beerDto.beerName())) {
            throw new IllegalArgumentException("Beer name cannot be empty");
        }

        if (!StringUtils.hasText(beerDto.beerStyle())) {
            throw new IllegalArgumentException("Beer style cannot be empty");
        }

        if (beerDto.price() == null || beerDto.price().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Beer price must be greater than zero");
        }

        if (beerDto.quantityOnHand() != null && beerDto.quantityOnHand() < 0) {
            throw new IllegalArgumentException("Quantity on hand cannot be negative");
        }
    }
}
