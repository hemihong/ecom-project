package org.ecom.productcatalog.order.controller;

import lombok.RequiredArgsConstructor;
import org.ecom.productcatalog.admin.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders/dashboard")
@RequiredArgsConstructor
public class OrderDashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<?> getStats() {
        return ResponseEntity.ok(dashboardService.getDashboardStats());
    }
}
