package com.sapo.mockproject.product.infrastructure.repository;

import com.sapo.mockproject.product.domain.model.Category;
import com.sapo.mockproject.product.domain.repository.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaCategoryRepository extends JpaRepository<Category, Long>, CategoryRepository {
    @Override
    Page<Category> findAll(Pageable pageable);
}
