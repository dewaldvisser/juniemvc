package guru.springframework.juniemvc.integration;

import guru.springframework.juniemvc.models.BeerDto;
import guru.springframework.juniemvc.models.BeerOrderDto;
import guru.springframework.juniemvc.models.CreateBeerOrderCommand;
import guru.springframework.juniemvc.models.CreateBeerOrderLineCommand;
import guru.springframework.juniemvc.services.BeerOrderService;
import guru.springframework.juniemvc.services.BeerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for beer order functionality
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
@Rollback
class BeerOrderIntegrationTest {

    @Autowired
    private BeerService beerService;

    @Autowired
    private BeerOrderService beerOrderService;

    @Test
    void testCreateBeerOrder() {
        System.out.println("[DEBUG_LOG] Starting testCreateBeerOrder");

        // First, create a beer to order
        BeerDto beerDto = new BeerDto(
                null, // id
                null, // version
                "Test Beer", // beerName
                "IPA", // beerStyle
                "123456789", // upc
                100, // quantityOnHand
                new BigDecimal("12.99"), // price
                null, // createdDate
                null // updateDate
        );

        BeerDto savedBeer = beerService.saveBeer(beerDto);
        System.out.println("[DEBUG_LOG] Created beer with ID: " + savedBeer.id());

        // Create order line command
        CreateBeerOrderLineCommand orderLineCommand = new CreateBeerOrderLineCommand(
                savedBeer.id(),
                5
        );

        // Create order command
        CreateBeerOrderCommand orderCommand = new CreateBeerOrderCommand(
                "CUSTOMER-123",
                List.of(orderLineCommand)
        );

        // Create the order
        BeerOrderDto createdOrder = beerOrderService.createBeerOrder(orderCommand);
        System.out.println("[DEBUG_LOG] Created order with ID: " + createdOrder.id());

        // Verify the order
        assertThat(createdOrder).isNotNull();
        assertThat(createdOrder.id()).isNotNull();
        assertThat(createdOrder.customerRef()).isEqualTo("CUSTOMER-123");
        assertThat(createdOrder.status()).isEqualTo("PENDING");
        assertThat(createdOrder.paymentAmount()).isEqualTo(new BigDecimal("64.95")); // 5 * 12.99
        assertThat(createdOrder.beerOrderLines()).hasSize(1);

        // Verify the order line
        var orderLine = createdOrder.beerOrderLines().iterator().next();
        assertThat(orderLine.beerId()).isEqualTo(savedBeer.id());
        assertThat(orderLine.orderQuantity()).isEqualTo(5);
        assertThat(orderLine.quantityAllocated()).isEqualTo(0);
        assertThat(orderLine.status()).isEqualTo("PENDING");

        System.out.println("[DEBUG_LOG] Order verification completed successfully");
    }

    @Test
    void testGetAllBeerOrders() {
        System.out.println("[DEBUG_LOG] Starting testGetAllBeerOrders");

        // Get all orders (should work even if empty)
        List<BeerOrderDto> orders = beerOrderService.getAllBeerOrders();
        assertThat(orders).isNotNull();

        System.out.println("[DEBUG_LOG] Retrieved " + orders.size() + " orders");
    }

    @Test
    void testUpdateOrderStatus() {
        System.out.println("[DEBUG_LOG] Starting testUpdateOrderStatus");

        // First, create a beer and order
        BeerDto beerDto = new BeerDto(
                null, // id
                null, // version
                "Status Test Beer", // beerName
                "Lager", // beerStyle
                "987654321", // upc
                50, // quantityOnHand
                new BigDecimal("8.99"), // price
                null, // createdDate
                null // updateDate
        );

        BeerDto savedBeer = beerService.saveBeer(beerDto);

        CreateBeerOrderLineCommand orderLineCommand = new CreateBeerOrderLineCommand(
                savedBeer.id(),
                2
        );

        CreateBeerOrderCommand orderCommand = new CreateBeerOrderCommand(
                "CUSTOMER-456",
                List.of(orderLineCommand)
        );

        BeerOrderDto createdOrder = beerOrderService.createBeerOrder(orderCommand);
        System.out.println("[DEBUG_LOG] Created order for status test with ID: " + createdOrder.id());

        // Update status to CONFIRMED
        BeerOrderDto updatedOrder = beerOrderService.updateBeerOrderStatus(createdOrder.id(), "CONFIRMED");

        assertThat(updatedOrder.status()).isEqualTo("CONFIRMED");
        System.out.println("[DEBUG_LOG] Successfully updated order status to CONFIRMED");
    }
}
