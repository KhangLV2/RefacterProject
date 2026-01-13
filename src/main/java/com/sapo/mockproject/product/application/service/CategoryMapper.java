package com.sapo.mockproject.product.application.service;

import com.sapo.mockproject.product.application.model.request.Category.CategoryCreateRequest;
import com.sapo.mockproject.product.application.model.request.Category.CategoryUpdateRequest;
import com.sapo.mockproject.product.application.model.response.CategoryResponse;
import com.sapo.mockproject.product.domain.model.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public Category toCategory(CategoryCreateRequest categoryCreateRequest){
        return Category.builder()
                .name(categoryCreateRequest.getName())
                .build();
    }

    public CategoryResponse toCategoryResponse(Category category){
        CategoryResponse response = new CategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        return response;
    }

    public void toCategory(CategoryUpdateRequest categoryUpdateRequest, Category category){
        category.setName(categoryUpdateRequest.getName());
    }

}
