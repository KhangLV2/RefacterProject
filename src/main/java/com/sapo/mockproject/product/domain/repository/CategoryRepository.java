package com.sapo.mockproject.product.domain.repository;

import com.sapo.mockproject.product.domain.model.Category;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Domain repository contract for Category.
 */
public interface CategoryRepository {
    Page<Category> findAll(Pageable pageable);

    Category save(Category category);

    Optional<Category> findById(Long id);

    List<Category> findAllById(Iterable<Long> ids);

    long count();
}
