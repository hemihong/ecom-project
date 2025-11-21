package org.ecom.productcatalog.admin.controller;

import lombok.RequiredArgsConstructor;
import org.ecom.productcatalog.order.entities.Order;
import org.ecom.productcatalog.order.repository.OrderRepository;
import org.ecom.productcatalog.order.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderRepository orderRepository;
    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<?> listAll() {
        List<Order> list = orderRepository.findAll();
        return ResponseEntity.ok(list);
    }

    @PostMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        orderService.updateOrderStatus(id, status);
        return ResponseEntity.ok(Map.of("message", "Status updated"));
    }
}
