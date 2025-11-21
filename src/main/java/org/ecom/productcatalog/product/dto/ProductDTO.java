package org.ecom.productcatalog.product.dto;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class ProductDTO {
    private Long id;
    private String name;
    private String description;
    private Double price;
    private Integer stock;
    private Double rating;
    private String imageUrl;
    private String categoryName;
}
