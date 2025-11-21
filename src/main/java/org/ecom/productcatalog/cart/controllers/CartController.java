package org.ecom.productcatalog.cart.controllers;

import lombok.RequiredArgsConstructor;
import org.ecom.productcatalog.cart.entities.Cart;
import org.ecom.productcatalog.cart.entities.CartItem;
import org.ecom.productcatalog.cart.services.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // Get user's cart
    @GetMapping
    public ResponseEntity<Cart> getCart(Authentication authentication) {
        String email = authentication.getName();
        Cart cart = cartService.getCartForUser(email);
        return ResponseEntity.ok(cart);
    }

    // Add to cart
    @PostMapping("/add")
    public ResponseEntity<Cart> addToCart(Authentication authentication, @RequestBody CartItem item) {
        String email = authentication.getName();
        Cart updated = cartService.addToCart(email, item);
        return ResponseEntity.created(URI.create("/api/cart")).body(updated);
    }

    // Update quantity of a cart item
    @PutMapping("/item/{id}")
    public ResponseEntity<Cart> updateItem(Authentication authentication,
                                           @PathVariable("id") Long cartItemId,
                                           @RequestParam("qty") Integer qty) {
        String email = authentication.getName();
        Cart cart = cartService.updateItemQuantity(email, cartItemId, qty);
        return ResponseEntity.ok(cart);
    }

    // Remove item
    @DeleteMapping("/item/{id}")
    public ResponseEntity<Cart> removeItem(Authentication authentication,
                                           @PathVariable("id") Long cartItemId) {
        String email = authentication.getName();
        Cart cart = cartService.removeItem(email, cartItemId);
        return ResponseEntity.ok(cart);
    }

    // Clear cart
    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart(Authentication authentication) {
        String email = authentication.getName();
        cartService.clearCart(email);
        return ResponseEntity.noContent().build();
    }

    // List items
    @GetMapping("/items")
    public ResponseEntity<List<CartItem>> listItems(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(cartService.listItems(email));
    }
}
