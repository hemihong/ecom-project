package org.ecom.productcatalog.product.dto;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class ProductCreateDTO {
    private String name;
    private String description;
    private Double price;
    private Integer stock;
    private Long categoryId;
}
