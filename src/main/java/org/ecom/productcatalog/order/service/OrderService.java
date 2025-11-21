package org.ecom.productcatalog.order.service;

import org.ecom.productcatalog.order.entities.Order;

import java.util.List;

public interface OrderService {

    Order createOrder(String userEmail, String paymentId);

    List<Order> getOrdersForUser(String userEmail);

    Order getOrderById(Long id);
}
