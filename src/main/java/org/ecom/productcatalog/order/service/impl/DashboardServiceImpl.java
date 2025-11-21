package org.ecom.productcatalog.order.service.impl;

import lombok.RequiredArgsConstructor;
import org.ecom.productcatalog.order.repository.OrderRepository;
import org.ecom.productcatalog.order.service.DashboardService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final OrderRepository orderRepository;

    // 1. Total Revenue
    @Override
    public BigDecimal getTotalRevenue() {
        return orderRepository.getTotalRevenue() != null
                ? orderRepository.getTotalRevenue()
                : BigDecimal.ZERO;
    }

    // 2. Sales Grouped by Date
    @Override
    public List<Map<String, Object>> getSalesByDate() {
        List<Object[]> rows = orderRepository.getSalesGroupedByDate();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Object[] row : rows) {
            Map<String, Object> map = new HashMap<>();
            map.put("date", row[0].toString());
            map.put("total", row[1]);
            result.add(map);
        }

        return result;
    }

    // 3. Top Selling Products
    @Override
    public List<Map<String, Object>> getTopSellingProducts() {
        List<Object[]> rows = orderRepository.getTopSellingProducts();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Object[] row : rows) {
            Map<String, Object> map = new HashMap<>();
            map.put("productName", row[0]);
            map.put("quantitySold", row[1]);
            result.add(map);
        }

        return result;
    }

    // Combined Summary for Admin Dashboard
    @Override
    public Map<String, Object> getAdminDashboardSummary() {
        return Map.of(
                "totalRevenue", getTotalRevenue(),
                "salesByDate", getSalesByDate(),
                "topSellingProducts", getTopSellingProducts()
        );
    }
}
