package com.sapo.mockproject.product.application.model.response;

import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductResponse {
    private Long id;
    private String name;
    private CategoryResponse category;
    private String description;
    private String option1name;
    private String option2name;
    private String option3name;
    private List<ProductVariantResponse> variants;
    private Integer variantCount;
    private String thumbnail;
    private Long quantity;
    private Date createdDate;
    private String createdBy;
}
