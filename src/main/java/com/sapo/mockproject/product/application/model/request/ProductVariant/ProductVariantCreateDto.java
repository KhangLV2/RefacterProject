package com.sapo.mockproject.product.application.model.request.ProductVariant;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductVariantCreateDto {
    String sku;
    @Min(value = 0, message = "Min of price is 0")
    Double price;
    @Max(value = 999999999, message = "Max of stock is 999999999")
    @Min(value = 0, message = "Min of stock is 0")
    Long stock;
    String option1value;
    String option2value;
    String option3value;
}
