package org.ecom.productcatalog.admin.service;

import lombok.RequiredArgsConstructor;
import org.ecom.productcatalog.order.repository.OrderRepository;
import org.ecom.productcatalog.product.repository.ProductRepository;
import org.ecom.productcatalog.auth.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public Map<String, Object> getDashboardStats() {

        long totalUsers = userRepository.count();
        long totalProducts = productRepository.count();
        long totalOrders = orderRepository.count();

        BigDecimal totalRevenue = orderRepository.getTotalRevenue();
        if (totalRevenue == null) totalRevenue = BigDecimal.ZERO;

        Map<String, Object> stats = new HashMap<>();

        stats.put("totalUsers", totalUsers);
        stats.put("totalProducts", totalProducts);
        stats.put("totalOrders", totalOrders);
        stats.put("totalRevenue", totalRevenue);

        // -----------------------
        // FORMAT SALES BY DATE
        // -----------------------
        List<Object[]> salesData = orderRepository.getSalesGroupedByDate();
        stats.put("salesByDate", salesData.stream().map(row -> Map.of(
                "date", row[0],
                "total", row[1]
        )).toList());

        // -----------------------
        // FORMAT TOP PRODUCTS
        // -----------------------
        List<Object[]> topData = orderRepository.getTopSellingProducts();
        stats.put("topProducts", topData.stream().map(row -> Map.of(
                "product", row[0],
                "quantity", row[1]
        )).toList());

        return stats;
    }
}
