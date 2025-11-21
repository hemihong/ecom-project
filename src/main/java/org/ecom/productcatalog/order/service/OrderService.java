package org.ecom.productcatalog.order.service;

import org.ecom.productcatalog.order.entities.Order;
import java.util.List;

public interface OrderService {

    // Create order (Stripe / KHQR)
    Order createOrder(String userEmail, String paymentId);

    // Checkout from cart (KHQR flow)
    CheckoutResult checkoutFromCart(Long userId, Long cartId);

    // Get specific order
    Order getOrderById(Long id);

    // Get all orders of a user
    List<Order> getOrdersForUser(String userEmail);

    // ⭐ ADD THIS (fix AdminOrderController error)
    void updateOrderStatus(Long orderId, String status);

    // DTO returned to frontend after checkout
    record CheckoutResult(Long orderId, String qrBase64, String paymentLink) {}
}
