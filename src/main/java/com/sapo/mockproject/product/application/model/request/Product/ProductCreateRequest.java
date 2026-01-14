package com.sapo.mockproject.product.application.model.request.Product;

import com.sapo.mockproject.product.application.model.request.ProductVariant.ProductVariantCreateRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductCreateRequest {
    @NotBlank(message = "Name is required")
    String name;
    String description;
    @NotNull(message = "Category is required")
    Long categoryId;
    String option1name;
    String option2name;
    String option3name;
    MultipartFile imageUrl;
    List<ProductVariantCreateRequest> variants;
}
