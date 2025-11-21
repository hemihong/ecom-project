package org.ecom.productcatalog.order.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface DashboardService {

    BigDecimal getTotalRevenue();

    List<Map<String, Object>> getSalesByDate();

    List<Map<String, Object>> getTopSellingProducts();

    Map<String, Object> getAdminDashboardSummary();
}
