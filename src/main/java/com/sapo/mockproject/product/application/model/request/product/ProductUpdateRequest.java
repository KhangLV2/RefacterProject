package com.sapo.mockproject.product.application.model.request.product;

import java.util.List;

import com.sapo.mockproject.product.application.model.request.productVariant.ProductVariantUpdateRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class ProductUpdateRequest {
    @NotBlank(message = "Name is not null")
    String name;
    String description;
    @NotNull(message = "Category not null")
    Long categoryId;
    String option1name;
    String option2name;
    String option3name;
    MultipartFile imageUrl;
    String thumbnailUrl;
    List<ProductVariantUpdateRequest> variants;
}
