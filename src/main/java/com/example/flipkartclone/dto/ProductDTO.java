package com.example.flipkartclone.dto;

import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDTO {
    private Long id;
    private String name;
    private String sku;
    private String description;
    private BigDecimal price;
    private BigDecimal discount;
    private Integer stockQuantity;
    private String imageUrl;
    private Double rating;
    private Integer reviewCount;
    private Long categoryId;
    private String categoryName;
    private Boolean active;

    public BigDecimal getFinalPrice() {
        if (discount != null && discount.compareTo(BigDecimal.ZERO) > 0) {
            return price.subtract(discount);
        }
        return price;
    }

    public Double getDiscountPercentage() {
        if (discount != null && discount.compareTo(BigDecimal.ZERO) > 0) {
            return (discount.doubleValue() / price.doubleValue()) * 100;
        }
        return 0.0;
    }
}

