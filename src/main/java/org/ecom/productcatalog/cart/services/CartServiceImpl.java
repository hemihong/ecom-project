package org.ecom.productcatalog.cart.services;

import lombok.RequiredArgsConstructor;
import org.ecom.productcatalog.auth.entities.User;
import org.ecom.productcatalog.auth.repository.UserRepository;
import org.ecom.productcatalog.cart.entities.Cart;
import org.ecom.productcatalog.cart.entities.CartItem;
import org.ecom.productcatalog.cart.repository.CartItemRepository;
import org.ecom.productcatalog.cart.repository.CartRepository;
import org.ecom.productcatalog.product.entities.Product;
import org.ecom.productcatalog.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;


import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @Override
    public Cart getCartForUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return cartRepository.findByUser(user).orElseGet(() -> {
            Cart c = new Cart();
            c.setUser(user);
            return cartRepository.save(c);
        });
    }

    @Override
    public Cart addToCart(String userEmail, CartItem item) {

        Cart cart = getCartForUser(userEmail);

        CartItem existing = cart.getItems().stream()
                .filter(ci -> ci.getProductId().equals(item.getProductId()))
                .findFirst()
                .orElse(null);

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + (item.getQuantity() == null ? 1 : item.getQuantity()));
            cartItemRepository.save(existing);
        }
        else {
            Product p = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            // ensure price is BigDecimal
            if (p.getPrice() instanceof BigDecimal) {
                item.setPrice((BigDecimal) p.getPrice());
            } else {
                item.setPrice(BigDecimal.valueOf(Double.parseDouble(p.getPrice().toString())));
            }

            item.setProductName(p.getName());
            item.setProductImageUrl(p.getImageUrl());
            item.setQuantity(item.getQuantity() == null ? 1 : item.getQuantity());

            cart.addItem(item);
            cartItemRepository.save(item);
        }

        return cartRepository.save(cart);
    }

    @Override
    public Cart updateItemQuantity(String userEmail, Long cartItemId, Integer quantity) {
        Cart cart = getCartForUser(userEmail);
        CartItem item = cart.getItems().stream()
                .filter(ci -> ci.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (quantity <= 0) {
            cart.removeItem(item);
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }

        return cartRepository.save(cart);
    }

    @Override
    public Cart removeItem(String userEmail, Long cartItemId) {
        Cart cart = getCartForUser(userEmail);
        CartItem item = cart.getItems().stream()
                .filter(ci -> ci.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        cart.removeItem(item);
        cartItemRepository.delete(item);
        return cartRepository.save(cart);
    }

    @Override
    public void clearCart(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        cartRepository.findByUser(user).ifPresent(cartRepository::delete);
    }

    @Override
    public List<CartItem> listItems(String userEmail) {
        return getCartForUser(userEmail).getItems();
    }
}
