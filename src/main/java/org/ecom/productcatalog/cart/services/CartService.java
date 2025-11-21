package org.ecom.productcatalog.cart.services;

import org.ecom.productcatalog.cart.entities.Cart;
import org.ecom.productcatalog.cart.entities.CartItem;

import java.util.List;

public interface CartService {

    Cart getCartForUser(String userEmail);

    Cart addToCart(String userEmail, CartItem item);

    Cart updateItemQuantity(String userEmail, Long cartItemId, Integer quantity);

    Cart removeItem(String userEmail, Long cartItemId);

    void clearCart(String userEmail);

    List<CartItem> listItems(String userEmail);
}
