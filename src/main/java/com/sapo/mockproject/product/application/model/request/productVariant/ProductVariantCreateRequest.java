package com.sapo.mockproject.product.application.model.request.productVariant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
@Getter
@Setter
public class ProductVariantCreateRequest {
    private String sku;
    private BigDecimal price;
    private Long stock;
    private String imageUrl;
    private String option1value;
    private String option2value;
    private String option3value;
}
