package org.example.cli;

import org.example.service.AddressService;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.PaymentService;
import org.example.service.ReviewService;
import org.example.service.UserService;
import org.example.service.gateway.GatewaySimulationControl;
import org.example.service.port.CategoryReader;
import org.example.service.port.ProductAdminOperations;
import org.example.service.port.ProductCatalogReader;
import org.example.service.port.SessionReader;

import java.util.Optional;

/**
 * Presentation-layer dependency bundle passed from the bootstrap composition root into
 * {@link CliApplication}. Keeps {@code org.example.cli} decoupled from concrete wiring and
 * repository implementations.
 */
public record CliDependencies(
    SessionReader sessionReader,
    AuthService authService,
    UserService userService,
    AddressService addressService,
    CategoryReader categoryReader,
    ProductCatalogReader productCatalogReader,
    ProductAdminOperations productAdminOperations,
    InventoryService inventoryService,
    CartService cartService,
    OrderService orderService,
    PaymentService paymentService,
    ReviewService reviewService,
    Optional<GatewaySimulationControl> simulationControl) {
}
