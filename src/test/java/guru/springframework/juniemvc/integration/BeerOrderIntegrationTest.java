package guru.springframework.juniemvc.integration;

import guru.springframework.juniemvc.models.BeerDto;
import guru.springframework.juniemvc.models.BeerOrderDto;
import guru.springframework.juniemvc.models.BeerOrderShipmentDto;
import guru.springframework.juniemvc.models.CreateBeerOrderCommand;
import guru.springframework.juniemvc.models.CreateBeerOrderLineCommand;
import guru.springframework.juniemvc.models.CreateBeerOrderShipmentCommand;
import guru.springframework.juniemvc.services.BeerOrderService;
import guru.springframework.juniemvc.services.BeerOrderShipmentService;
import guru.springframework.juniemvc.services.BeerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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

    @Autowired
    private BeerOrderShipmentService beerOrderShipmentService;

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

    @Test
    void testCreateShipmentForBeerOrder() {
        System.out.println("[DEBUG_LOG] Starting testCreateShipmentForBeerOrder");

        // First, create a beer and order
        BeerDto beerDto = new BeerDto(
                null, // id
                null, // version
                "Shipment Test Beer", // beerName
                "Stout", // beerStyle
                "555666777", // upc
                25, // quantityOnHand
                new BigDecimal("15.99"), // price
                null, // createdDate
                null // updateDate
        );

        BeerDto savedBeer = beerService.saveBeer(beerDto);

        CreateBeerOrderLineCommand orderLineCommand = new CreateBeerOrderLineCommand(
                savedBeer.id(),
                3
        );

        CreateBeerOrderCommand orderCommand = new CreateBeerOrderCommand(
                "CUSTOMER-SHIPMENT",
                List.of(orderLineCommand)
        );

        BeerOrderDto createdOrder = beerOrderService.createBeerOrder(orderCommand);
        System.out.println("[DEBUG_LOG] Created order for shipment test with ID: " + createdOrder.id());

        // Create a shipment for the order
        CreateBeerOrderShipmentCommand shipmentCommand = new CreateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 15, 14, 30),
                "FedEx",
                "SHIP123456789",
                createdOrder.id()
        );

        BeerOrderShipmentDto createdShipment = beerOrderShipmentService.createBeerOrderShipment(shipmentCommand);

        // Verify the shipment
        assertThat(createdShipment).isNotNull();
        assertThat(createdShipment.id()).isNotNull();
        assertThat(createdShipment.carrier()).isEqualTo("FedEx");
        assertThat(createdShipment.trackingNumber()).isEqualTo("SHIP123456789");
        assertThat(createdShipment.beerOrderId()).isEqualTo(createdOrder.id());
        assertThat(createdShipment.shipmentDate()).isEqualTo(LocalDateTime.of(2023, 12, 15, 14, 30));

        System.out.println("[DEBUG_LOG] Created shipment with ID: " + createdShipment.id());

        // Verify we can retrieve shipments by beer order ID
        List<BeerOrderShipmentDto> orderShipments = beerOrderShipmentService.getBeerOrderShipmentsByBeerOrderId(createdOrder.id());
        assertThat(orderShipments).hasSize(1);
        assertThat(orderShipments.get(0).id()).isEqualTo(createdShipment.id());

        System.out.println("[DEBUG_LOG] Successfully verified shipment relationship with beer order");
    }

    @Test
    void testMultipleShipmentsForBeerOrder() {
        System.out.println("[DEBUG_LOG] Starting testMultipleShipmentsForBeerOrder");

        // Create a beer and order
        BeerDto beerDto = new BeerDto(
                null, // id
                null, // version
                "Multi Shipment Beer", // beerName
                "Pilsner", // beerStyle
                "999888777", // upc
                75, // quantityOnHand
                new BigDecimal("9.99"), // price
                null, // createdDate
                null // updateDate
        );

        BeerDto savedBeer = beerService.saveBeer(beerDto);

        CreateBeerOrderLineCommand orderLineCommand = new CreateBeerOrderLineCommand(
                savedBeer.id(),
                10
        );

        CreateBeerOrderCommand orderCommand = new CreateBeerOrderCommand(
                "CUSTOMER-MULTI-SHIP",
                List.of(orderLineCommand)
        );

        BeerOrderDto createdOrder = beerOrderService.createBeerOrder(orderCommand);
        System.out.println("[DEBUG_LOG] Created order for multi-shipment test with ID: " + createdOrder.id());

        // Create first shipment
        CreateBeerOrderShipmentCommand shipment1Command = new CreateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 16, 9, 0),
                "UPS",
                "UPS001",
                createdOrder.id()
        );

        BeerOrderShipmentDto shipment1 = beerOrderShipmentService.createBeerOrderShipment(shipment1Command);

        // Create second shipment
        CreateBeerOrderShipmentCommand shipment2Command = new CreateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 17, 10, 30),
                "DHL",
                "DHL002",
                createdOrder.id()
        );

        BeerOrderShipmentDto shipment2 = beerOrderShipmentService.createBeerOrderShipment(shipment2Command);

        // Verify both shipments are associated with the order
        List<BeerOrderShipmentDto> orderShipments = beerOrderShipmentService.getBeerOrderShipmentsByBeerOrderId(createdOrder.id());
        assertThat(orderShipments).hasSize(2);
        assertThat(orderShipments).extracting(BeerOrderShipmentDto::carrier)
                .containsExactlyInAnyOrder("UPS", "DHL");
        assertThat(orderShipments).extracting(BeerOrderShipmentDto::trackingNumber)
                .containsExactlyInAnyOrder("UPS001", "DHL002");

        System.out.println("[DEBUG_LOG] Successfully created and verified multiple shipments for single order");
    }

    @Test
    void testBeerOrderAndShipmentLifecycle() {
        System.out.println("[DEBUG_LOG] Starting testBeerOrderAndShipmentLifecycle");

        // Create a complete lifecycle test: create order, ship it, update status
        BeerDto beerDto = new BeerDto(
                null, // id
                null, // version
                "Lifecycle Test Beer", // beerName
                "Wheat", // beerStyle
                "111222333", // upc
                30, // quantityOnHand
                new BigDecimal("11.50"), // price
                null, // createdDate
                null // updateDate
        );

        BeerDto savedBeer = beerService.saveBeer(beerDto);

        // 1. Create order
        CreateBeerOrderLineCommand orderLineCommand = new CreateBeerOrderLineCommand(
                savedBeer.id(),
                4
        );

        CreateBeerOrderCommand orderCommand = new CreateBeerOrderCommand(
                "CUSTOMER-LIFECYCLE",
                List.of(orderLineCommand)
        );

        BeerOrderDto createdOrder = beerOrderService.createBeerOrder(orderCommand);
        assertThat(createdOrder.status()).isEqualTo("PENDING");

        // 2. Confirm the order
        BeerOrderDto confirmedOrder = beerOrderService.updateBeerOrderStatus(createdOrder.id(), "CONFIRMED");
        assertThat(confirmedOrder.status()).isEqualTo("CONFIRMED");

        // 3. Create shipment for confirmed order
        CreateBeerOrderShipmentCommand shipmentCommand = new CreateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 18, 16, 45),
                "USPS",
                "USPS999888777",
                confirmedOrder.id()
        );

        BeerOrderShipmentDto createdShipment = beerOrderShipmentService.createBeerOrderShipment(shipmentCommand);

        // 4. Update order status to shipped
        BeerOrderDto shippedOrder = beerOrderService.updateBeerOrderStatus(confirmedOrder.id(), "SHIPPED");
        assertThat(shippedOrder.status()).isEqualTo("SHIPPED");

        // 5. Verify shipment still exists and is properly linked
        List<BeerOrderShipmentDto> finalShipments = beerOrderShipmentService.getBeerOrderShipmentsByBeerOrderId(shippedOrder.id());
        assertThat(finalShipments).hasSize(1);
        assertThat(finalShipments.get(0).carrier()).isEqualTo("USPS");
        assertThat(finalShipments.get(0).trackingNumber()).isEqualTo("USPS999888777");

        System.out.println("[DEBUG_LOG] Successfully completed full beer order and shipment lifecycle test");
    }
}
