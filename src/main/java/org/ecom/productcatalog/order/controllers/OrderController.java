package org.ecom.productcatalog.order.controllers;

import lombok.RequiredArgsConstructor;
import org.ecom.productcatalog.order.entities.Order;
import org.ecom.productcatalog.order.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // Create order after successful Stripe payment
    @PostMapping("/place")
    public ResponseEntity<Order> placeOrder(
            Authentication authentication,
            @RequestBody Map<String, String> body) {

        String email = authentication.getName();
        String paymentId = body.get("paymentId");

        Order order = orderService.createOrder(email, paymentId);

        return ResponseEntity.created(URI.create("/api/orders/" + order.getId()))
                .body(order);
    }

    // Get logged-in user's orders
    @GetMapping
    public ResponseEntity<List<Order>> getUserOrders(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(orderService.getOrdersForUser(email));
    }

    // Get one order
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }
}
