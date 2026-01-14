package com.sapo.mockproject.product.application.service;

import com.sapo.mockproject.product.application.model.Transfer.Excel.ProductVariantExcelDto;
import com.sapo.mockproject.product.application.model.response.ProductVariantResponse;
import com.sapo.mockproject.product.domain.model.ProductVariant;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductVariantMapper {

    ProductVariantResponse toProductvariantResponse(ProductVariant productVariant);

    ProductVariantExcelDto toProductVariantExcelDto(ProductVariant productVariant);
}

