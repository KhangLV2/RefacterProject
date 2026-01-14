package com.sapo.mockproject.product.application.service;

import com.sapo.mockproject.product.application.model.response.ProductResponse;
import com.sapo.mockproject.product.domain.model.Product;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {ProductVariantMapper.class, CategoryMapper.class})
public interface ProductMapper {

    ProductResponse toProductResponse(Product product);
}


