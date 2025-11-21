package org.ecom.productcatalog.order.service;

import lombok.RequiredArgsConstructor;
import org.ecom.productcatalog.auth.entities.User;
import org.ecom.productcatalog.auth.repository.UserRepository;
import org.ecom.productcatalog.cart.entities.Cart;
import org.ecom.productcatalog.cart.entities.CartItem;
import org.ecom.productcatalog.cart.repository.CartRepository;
import org.ecom.productcatalog.order.entities.Order;
import org.ecom.productcatalog.order.entities.OrderItem;
import org.ecom.productcatalog.order.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;

    @Override
    public Order createOrder(String userEmail, String paymentId) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("User cart not found"));

        Order order = new Order();
        order.setUser(user);
        order.setPaymentId(paymentId);
        order.setPaymentStatus("PAID");

        double total = 0;

        for (CartItem cItem : cart.getItems()) {
            OrderItem oItem = new OrderItem();
            oItem.setProductId(cItem.getProductId());
            oItem.setProductName(cItem.getProductName());
            oItem.setProductImageUrl(cItem.getProductImageUrl());
            oItem.setPrice(cItem.getPrice());
            oItem.setQuantity(cItem.getQuantity());

            order.addItem(oItem);

            total += cItem.getPrice() * cItem.getQuantity();
        }

        order.setTotalAmount(total);

        // Clear cart
        cartRepository.delete(cart);

        return orderRepository.save(order);
    }

    @Override
    public List<Order> getOrdersForUser(String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return orderRepository.findByUser(user);
    }

    @Override
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }
}
