package org.ecom.productcatalog.cart.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "cart_items")
@Getter @Setter @NoArgsConstructor
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;
    private String productName;

    @Column(precision = 12, scale = 2)
    private BigDecimal price;

    private Integer quantity;

    private String productImageUrl;

    @ManyToOne
    @JoinColumn(name = "cart_id")
    private Cart cart;
}
