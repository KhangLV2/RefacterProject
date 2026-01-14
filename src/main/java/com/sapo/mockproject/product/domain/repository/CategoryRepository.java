package com.sapo.mockproject.product.domain.repository;

import com.sapo.mockproject.product.domain.model.Category;

import java.util.Optional;

public interface CategoryRepository {
    Optional<Category> findById(Long id);
}
