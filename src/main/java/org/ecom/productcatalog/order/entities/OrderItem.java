package org.ecom.productcatalog.order.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;

    private String productName;

    private String productImageUrl;

    @Column(precision = 15, scale = 2)
    private BigDecimal price;  // FIXED

    private int quantity;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

}
