package com.sapo.mockproject.product.application.model.request.Product;

import java.util.List;

import com.sapo.mockproject.product.application.model.request.ProductVariant.ProductVariantUpdateRequest;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductUpdateRequest {
    String name;
    String description;
    Long categoryId;
    String option1name;
    String option2name;
    String option3name;
    MultipartFile imageUrl;
    String thumbnailUrl;
    List<ProductVariantUpdateRequest> variants;
}
