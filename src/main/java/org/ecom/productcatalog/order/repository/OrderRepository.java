package org.ecom.productcatalog.order.repository;

import org.ecom.productcatalog.order.entities.Order;
import org.ecom.productcatalog.auth.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user);
}
