package guru.springframework.juniemvc.services;

import guru.springframework.juniemvc.entities.BeerOrder;
import guru.springframework.juniemvc.entities.BeerOrderShipment;
import guru.springframework.juniemvc.exceptions.BeerOrderNotFoundException;
import guru.springframework.juniemvc.exceptions.BeerOrderShipmentNotFoundException;
import guru.springframework.juniemvc.mappers.BeerOrderShipmentMapper;
import guru.springframework.juniemvc.models.BeerOrderShipmentDto;
import guru.springframework.juniemvc.models.CreateBeerOrderShipmentCommand;
import guru.springframework.juniemvc.models.UpdateBeerOrderShipmentCommand;
import guru.springframework.juniemvc.repositories.BeerOrderRepository;
import guru.springframework.juniemvc.repositories.BeerOrderShipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of BeerOrderShipmentService
 */
@Service
class BeerOrderShipmentServiceImpl implements BeerOrderShipmentService {

    private final BeerOrderShipmentRepository beerOrderShipmentRepository;
    private final BeerOrderRepository beerOrderRepository;
    private final BeerOrderShipmentMapper beerOrderShipmentMapper;

    public BeerOrderShipmentServiceImpl(BeerOrderShipmentRepository beerOrderShipmentRepository,
                                        BeerOrderRepository beerOrderRepository,
                                        BeerOrderShipmentMapper beerOrderShipmentMapper) {
        this.beerOrderShipmentRepository = beerOrderShipmentRepository;
        this.beerOrderRepository = beerOrderRepository;
        this.beerOrderShipmentMapper = beerOrderShipmentMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BeerOrderShipmentDto> getAllBeerOrderShipments() {
        return beerOrderShipmentRepository.findAll()
                .stream()
                .map(beerOrderShipmentMapper::entityToDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BeerOrderShipmentDto> getBeerOrderShipmentById(Integer id) {
        return beerOrderShipmentRepository.findById(id)
                .map(beerOrderShipmentMapper::entityToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BeerOrderShipmentDto> getBeerOrderShipmentsByBeerOrderId(Integer beerOrderId) {
        return beerOrderShipmentRepository.findByBeerOrderId(beerOrderId)
                .stream()
                .map(beerOrderShipmentMapper::entityToDto)
                .toList();
    }

    @Override
    @Transactional
    public BeerOrderShipmentDto createBeerOrderShipment(CreateBeerOrderShipmentCommand command) {
        // Validate that the beer order exists
        BeerOrder beerOrder = beerOrderRepository.findById(command.beerOrderId())
                .orElseThrow(() -> new BeerOrderNotFoundException(command.beerOrderId()));

        BeerOrderShipment shipment = beerOrderShipmentMapper.commandToEntity(command);
        shipment.setBeerOrder(beerOrder);

        BeerOrderShipment savedShipment = beerOrderShipmentRepository.save(shipment);
        return beerOrderShipmentMapper.entityToDto(savedShipment);
    }

    @Override
    @Transactional
    public BeerOrderShipmentDto updateBeerOrderShipment(Integer id, UpdateBeerOrderShipmentCommand command) {
        BeerOrderShipment existingShipment = beerOrderShipmentRepository.findById(id)
                .orElseThrow(() -> BeerOrderShipmentNotFoundException.byId(id));

        beerOrderShipmentMapper.updateEntityFromCommand(command, existingShipment);

        BeerOrderShipment updatedShipment = beerOrderShipmentRepository.save(existingShipment);
        return beerOrderShipmentMapper.entityToDto(updatedShipment);
    }

    @Override
    @Transactional
    public void deleteBeerOrderShipmentById(Integer id) {
        if (!beerOrderShipmentRepository.existsById(id)) {
            throw BeerOrderShipmentNotFoundException.byId(id);
        }
        beerOrderShipmentRepository.deleteById(id);
    }
}