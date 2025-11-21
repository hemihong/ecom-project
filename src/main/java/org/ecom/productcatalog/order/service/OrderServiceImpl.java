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
import org.ecom.productcatalog.util.QrCodeGenerator;
import org.ecom.productcatalog.service.TelegramService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final QrCodeGenerator qrCodeGenerator;
    private final TelegramService telegramService;

    @Value("${app.payment.base-url}")
    private String paymentBaseUrl;

    // ----------------------------------------------------
    // CHECKOUT FROM CART (KHQR flow)
    // ----------------------------------------------------
    @Override
    public CheckoutResult checkoutFromCart(Long userId, Long cartId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        Order order = new Order();
        order.setUser(user);
        order.setCreatedAt(LocalDateTime.now());
        order.setPaymentStatus("PENDING");

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cart.getItems()) {

            OrderItem oi = new OrderItem();
            oi.setProductId(item.getProductId());
            oi.setProductName(item.getProductName());
            oi.setProductImageUrl(item.getProductImageUrl());
            oi.setPrice(item.getPrice());  // already BigDecimal
            oi.setQuantity(item.getQuantity());
            oi.setOrder(order);

            order.getItems().add(oi);

            total = total.add(
                    item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
            );
        }

        order.setTotalAmount(total);

        // Save order
        Order saved = orderRepository.save(order);

        // Payment link (admin will confirm manually)
        String paymentLink = paymentBaseUrl + "?orderId=" + saved.getId();

        // Generate QR (KHQR or normal QR)
        String qrBase64 = qrCodeGenerator.generateQrBase64(paymentLink, 300, 300);

        saved.setPaymentId("PAYLINK:" + paymentLink);
        orderRepository.save(saved);

        // Telegram notification
        telegramService.sendMessage(
                String.format("New order #%d from %s. Total: %s",
                        saved.getId(), user.getEmail(), saved.getTotalAmount())
        );

        return new CheckoutResult(saved.getId(), qrBase64, paymentLink);
    }

    // ----------------------------------------------------
    // CREATE ORDER (Stripe or direct payment)
    // ----------------------------------------------------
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
        order.setCreatedAt(LocalDateTime.now());

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cItem : cart.getItems()) {

            OrderItem oItem = new OrderItem();
            oItem.setProductId(cItem.getProductId());
            oItem.setProductName(cItem.getProductName());
            oItem.setProductImageUrl(cItem.getProductImageUrl());
            oItem.setPrice(cItem.getPrice());
            oItem.setQuantity(cItem.getQuantity());
            oItem.setOrder(order);

            order.getItems().add(oItem);

            total = total.add(
                    cItem.getPrice().multiply(BigDecimal.valueOf(cItem.getQuantity()))
            );
        }

        order.setTotalAmount(total);

        cartRepository.delete(cart);

        return orderRepository.save(order);
    }

    // ----------------------------------------------------
    // USER ORDER HISTORY
    // ----------------------------------------------------
    @Override
    public List<Order> getOrdersForUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return orderRepository.findByUser(user);
    }

    // ----------------------------------------------------
    // GET ORDER BY ID
    // ----------------------------------------------------
    @Override
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    // ----------------------------------------------------
    // UPDATE ORDER STATUS (Admin)
    // ----------------------------------------------------
    @Override
    public void updateOrderStatus(Long orderId, String status) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setPaymentStatus(status);
        orderRepository.save(order);

        telegramService.sendMessage(
                String.format("Order #%d status updated to: %s", orderId, status)
        );
    }
}
