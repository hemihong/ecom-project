package org.ecom.productcatalog.order.repository;

import org.ecom.productcatalog.order.entities.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
