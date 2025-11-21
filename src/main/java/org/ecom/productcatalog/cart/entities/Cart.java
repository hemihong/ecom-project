package org.ecom.productcatalog.cart.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.ecom.productcatalog.auth.entities.User;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carts")
@Getter @Setter @NoArgsConstructor
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();

    // ADD THIS
    public void addItem(CartItem item) {
        items.add(item);
        item.setCart(this);
    }

    // ADD THIS
    public void removeItem(CartItem item) {
        items.remove(item);
        item.setCart(null);
    }
}
