package com.sapo.mockproject.product.application.service;

import com.sapo.mockproject.product.application.model.request.Category.CategoryCreateRequest;
import com.sapo.mockproject.product.application.model.request.Category.CategoryUpdateRequest;
import com.sapo.mockproject.product.application.model.response.CategoryResponse;
import com.sapo.mockproject.product.domain.model.Category;
import com.sapo.mockproject.product.domain.repository.CategoryRepository;
import com.sapo.mockproject.shared.domain.exception.AppException;
import com.sapo.mockproject.shared.domain.exception.ExceptionVariable;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CategoryService {
    CategoryRepository categoryRepository;
    CategoryMapper categoryMapper;

    @Transactional(readOnly = true)
    public PagedModel<CategoryResponse> getAllCategories(int page, int limit) {
        Pageable pageable = PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, "createdDate"));
        Page<Category> categories = categoryRepository.findAll(pageable);
        return new PagedModel<>(categories.map(this.categoryMapper::toCategoryResponse));
    }


    @Transactional
    public CategoryResponse createCategory(CategoryCreateRequest categoryCreateRequest) {
        Category category = this.categoryMapper.toCategory(categoryCreateRequest);
        this.categoryRepository.save(category);
        return this.categoryMapper.toCategoryResponse(category);
    }

    @Transactional(readOnly = true)
    public Category getCategoryEntityById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new AppException(ExceptionVariable.CATEGORY_NOT_FOUND));
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryUpdateRequest categoryUpdateRequest) {
        Category category = this.getCategoryEntityById(id);
        this.categoryMapper.toCategory(categoryUpdateRequest, category);
        this.categoryRepository.save(category);
        return this.categoryMapper.toCategoryResponse(category);
    }
}
