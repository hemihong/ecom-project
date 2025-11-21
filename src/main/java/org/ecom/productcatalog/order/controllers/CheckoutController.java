package org.ecom.productcatalog.order.controller;

import lombok.RequiredArgsConstructor;
import org.ecom.productcatalog.order.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<?> checkout(@RequestBody CheckoutRequest req) {

        var result = orderService.checkoutFromCart(req.userId(), req.cartId());

        return ResponseEntity.ok(Map.of(
                "orderId", result.orderId(),
                "qrBase64", result.qrBase64(),
                "paymentLink", result.paymentLink()
        ));
    }

    public record CheckoutRequest(Long userId, Long cartId) {}
}
