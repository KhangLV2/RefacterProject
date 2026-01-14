package com.sapo.mockproject.product.application.service;

import com.sapo.mockproject.product.application.model.response.CategoryResponse;
import com.sapo.mockproject.product.domain.model.Category;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryResponse toCategoryResponse(Category category);
}

