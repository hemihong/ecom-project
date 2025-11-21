package org.ecom.productcatalog.order.repository;

import org.ecom.productcatalog.order.entities.Order;
import org.ecom.productcatalog.auth.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user);

    @Query("SELECT SUM(o.totalAmount) FROM Order o")
    BigDecimal getTotalRevenue();

    // Returns List<Object[]> where Object[0] = date (java.time.LocalDate) and Object[1] = total (BigDecimal)
    @Query("SELECT FUNCTION('DATE', o.createdAt) AS d, SUM(o.totalAmount) AS total " +
            "FROM Order o GROUP BY FUNCTION('DATE', o.createdAt) ORDER BY d")
    List<Object[]> getSalesGroupedByDate();

    // Returns List<Object[]> where Object[0] = product name, Object[1] = qty (Long)
    @Query("SELECT oi.productName, SUM(oi.quantity) FROM OrderItem oi GROUP BY oi.productId, oi.productName ORDER BY SUM(oi.quantity) DESC")
    List<Object[]> getTopSellingProducts();
}
