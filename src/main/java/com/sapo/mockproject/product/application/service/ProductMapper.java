package com.sapo.mockproject.product.application.service;

import com.sapo.mockproject.product.application.model.response.ProductVariantResponse;
import com.sapo.mockproject.product.application.model.request.Product.ProductCreateRequest;
import com.sapo.mockproject.product.application.model.request.Product.ProductUpdateRequest;
import com.sapo.mockproject.product.application.model.response.ProductResponse;
import com.sapo.mockproject.product.domain.model.Category;
import com.sapo.mockproject.product.domain.model.Product;
import com.sapo.mockproject.product.domain.model.ProductVariant;
import com.sapo.mockproject.product.domain.repository.CategoryRepository;
import com.sapo.mockproject.product.domain.repository.ProductVariantRepository;
import com.sapo.mockproject.Utils.StorageUtil;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import com.sapo.mockproject.shared.domain.exception.AppException;
import com.sapo.mockproject.shared.domain.exception.ExceptionVariable;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductMapper {
    StorageUtil storageUtil;
    ProductVariantMapper productVariantMapper;
    CategoryRepository categoryRepository;
    ProductVariantRepository productVariantRepository;
    CategoryMapper categoryMapper;

    public Product toProduct(ProductCreateRequest productCreateRequest) {
        return Product.builder()
                .name(productCreateRequest.getName())
                .imageUrl((productCreateRequest.getImageUrl() != null && !productCreateRequest.getImageUrl().isEmpty()) ? this.storageUtil.uploadFile(productCreateRequest.getImageUrl()) : null)
                .description(productCreateRequest.getDescription())
                .option1name(productCreateRequest.getOption1name())
                .option2name(productCreateRequest.getOption2name())
                .option3name(productCreateRequest.getOption3name())
                .build();
    }

    public ProductResponse toProductResponse(Product product) {
        ProductResponse dto = new ProductResponse();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setCategory(this.categoryMapper.toCategoryResponse(product.getCategory()));
        dto.setDescription(product.getDescription());
        dto.setOption1name(product.getOption1name());
        dto.setOption2name(product.getOption2name());
        dto.setOption3name(product.getOption3name());
        List<ProductVariantResponse> variantList = product.getVariants().stream()
                .filter(productVariant -> !productVariant.isDeleted())
                .map(this.productVariantMapper::toProductvariantResponse)
                .collect(Collectors.toList());
        dto.setVariants(variantList);
        dto.setVariantCount(variantList.size());
        dto.setCreatedDate(new Date(product.getCreatedDate().toEpochMilli()));
        if (StringUtils.hasText(product.getImageUrl())) dto.setThumbnail(this.storageUtil.getImageUrl(product.getImageUrl()));
        long totalQuantity = variantList.stream()
                .mapToLong(v -> v.getStock() != null ? v.getStock() : 0)
                .sum();
        dto.setQuantity(totalQuantity);
        return dto;
    }

    public void toProduct(ProductUpdateRequest productUpdateRequest, Product product) {
        product.setName(productUpdateRequest.getName());
        product.setDescription(productUpdateRequest.getDescription());
        if (productUpdateRequest.getImageUrl() != null && !productUpdateRequest.getImageUrl().isEmpty()) {
            if (StringUtils.hasText(product.getImageUrl())) {
                this.storageUtil.deleteImage(product.getImageUrl());
            }
            product.setImageUrl(this.storageUtil.uploadFile(productUpdateRequest.getImageUrl()));
        } else {
            product.setImageUrl(productUpdateRequest.getThumbnailUrl());
        }
        product.setOption1name(productUpdateRequest.getOption1name());
        product.setOption2name(productUpdateRequest.getOption2name());
        product.setOption3name(productUpdateRequest.getOption3name());
        if (!CollectionUtils.isEmpty(productUpdateRequest.getVariants())) {
            List<ProductVariant> productVariants = new ArrayList<>();
            productUpdateRequest.getVariants().forEach(productVariantUpdateDto -> {
                ProductVariant productVariant;
                if (productVariantUpdateDto.getId() != null) {
                    productVariant = this.productVariantRepository.findById(productVariantUpdateDto.getId())
                            .orElseThrow(() -> new AppException(ExceptionVariable.PRODUCT_VARIANT_NOT_FOUND));
                } else {
                    productVariant = new ProductVariant();
                }
                productVariant.setProduct(product);
                productVariant = this.productVariantMapper.toProductVariant(productVariantUpdateDto, productVariant);
                productVariants.add(productVariant);
            });
            for (ProductVariant productVariant : product.getVariants()) {
                if (productVariants.stream().noneMatch(productVariant::equals)) {
                    productVariant.setDeleted(true);
                }
            }
            product.setVariants(productVariants);
        }
        Category category = this.categoryRepository.findById(productUpdateRequest.getCategoryId())
                .orElseThrow(() -> new AppException(ExceptionVariable.CATEGORY_NOT_FOUND));
        product.setCategory(category);
    }
}
