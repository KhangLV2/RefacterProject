package com.sapo.mockproject.product.application.service;

import com.sapo.mockproject.product.application.model.request.ProductVariant.ProductVariantUpdateDto;
import com.sapo.mockproject.product.application.model.response.ProductVariantResponse;
import com.sapo.mockproject.product.application.model.request.ProductVariant.ProductVariantCreateDto;
import com.sapo.mockproject.product.domain.model.Product;
import com.sapo.mockproject.product.domain.model.ProductVariant;
import com.sapo.mockproject.product.application.model.Transfer.Excel.ProductVariantExcelDto;
import com.sapo.mockproject.Utils.StorageUtil;
import java.math.BigDecimal;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductVariantMapper {
    StorageUtil storageUtil;

    public ProductVariantResponse toProductvariantResponse(ProductVariant productVariant) {
        ProductVariantResponse dto = new ProductVariantResponse();
        dto.setId(productVariant.getId());
        dto.setSku(productVariant.getSku());
        dto.setPrice(productVariant.getPrice());
        dto.setStock(productVariant.getStock());
        if (StringUtils.hasText(productVariant.getImageUrl())) dto.setImageUrl(this.storageUtil.getImageUrl(productVariant.getImageUrl()));
        dto.setOption1value(productVariant.getOption1value());
        dto.setOption2value(productVariant.getOption2value());
        dto.setOption3value(productVariant.getOption3value());
        dto.setProductId(productVariant.getProduct().getId());
        dto.setProductName(productVariant.getProduct().getName());
        return dto;
    }

    public ProductVariant toVariant(ProductVariantCreateDto variantCreateDto, Product product) {
        return ProductVariant.builder()
                .product(product)
                .sku(variantCreateDto.getSku())
                .price(BigDecimal.valueOf(variantCreateDto.getPrice()))
                .stock(variantCreateDto.getStock())
                .option1value(variantCreateDto.getOption1value())
                .option2value(variantCreateDto.getOption2value())
                .option3value(variantCreateDto.getOption3value())
                .build();
    }

    public ProductVariant toProductVariant(ProductVariantUpdateDto productVariantUpdateDto, ProductVariant productVariant) {
        productVariant.setId(productVariantUpdateDto.getId());
        productVariant.setSku(productVariantUpdateDto.getSku());
        productVariant.setPrice(BigDecimal.valueOf(productVariantUpdateDto.getPrice()));
        productVariant.setStock(productVariantUpdateDto.getStock());
        productVariant.setOption1value(productVariantUpdateDto.getOption1value());
        productVariant.setOption2value(productVariantUpdateDto.getOption2value());
        productVariant.setOption3value(productVariantUpdateDto.getOption3value());
        if (productVariantUpdateDto.getImageUrl() != null && !productVariantUpdateDto.getImageUrl().isEmpty()) {
            if (StringUtils.hasText(productVariant.getImageUrl())) {
                this.storageUtil.deleteImage(productVariant.getImageUrl());
            }
            productVariant.setImageUrl(this.storageUtil.uploadFile(productVariantUpdateDto.getImageUrl()));
        }
        return productVariant;
    }

    public ProductVariantExcelDto toProductVariantExcelDto(ProductVariant productVariant) {
        ProductVariantExcelDto productVariantExcelDto = new ProductVariantExcelDto();
        productVariantExcelDto.setProductName(productVariant.getProduct().getName());
        productVariantExcelDto.setPrice(productVariant.getPrice());
        productVariantExcelDto.setStock(productVariant.getStock());
        if (StringUtils.hasText(productVariant.getImageUrl())) {
            productVariantExcelDto.setImageUrl(this.storageUtil.getImageUrl(productVariant.getImageUrl()));
        }
        productVariantExcelDto.setSku(productVariant.getSku());
        productVariantExcelDto.setOption1value(productVariant.getOption1value());
        productVariantExcelDto.setOption2value(productVariant.getOption2value());
        productVariantExcelDto.setOption3value(productVariant.getOption3value());
        productVariantExcelDto.setCategory(productVariant.getProduct().getCategory().getName());
        productVariantExcelDto.setDescription(productVariant.getProduct().getDescription());
        productVariantExcelDto.setOption1name(productVariant.getProduct().getOption1name());
        productVariantExcelDto.setOption2name(productVariant.getProduct().getOption2name());
        productVariantExcelDto.setOption3name(productVariant.getProduct().getOption3name());
        if (StringUtils.hasText(productVariant.getProduct().getImageUrl())) productVariantExcelDto.setThumbnail(this.storageUtil.getImageUrl(productVariant.getProduct().getImageUrl()));
        productVariantExcelDto.setCreatedDate(productVariant.getProduct().getCreatedDate());
        productVariantExcelDto.setCreatedBy(productVariant.getProduct().getCreatedBy());
        return productVariantExcelDto;
    }
}
