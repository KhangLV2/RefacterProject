package com.sapo.mockproject.product.domain.repository;

import com.sapo.mockproject.product.domain.model.Product;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Pair;
import java.util.Optional;

/**
 * Domain repository contract for Product.
 */
public interface ProductRepository {
    Page<Product> searchProducts(String keyword,
                                 List<Long> categoryIds,
                                 LocalDate fromCreatedDate,
                                 LocalDate toCreatedDate,
                                 Pageable pageable);

    List<Product> findAllById(Iterable<Long> ids);

    Optional<Product> findById(Long id);

    Product save(Product product);

    long count();

    List<Pair<String, BigDecimal>> statisticsOverTime();
}
