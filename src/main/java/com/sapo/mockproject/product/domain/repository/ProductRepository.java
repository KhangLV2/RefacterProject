package com.sapo.mockproject.product.domain.repository;

import com.nimbusds.jose.util.Pair;
import com.sapo.mockproject.product.domain.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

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
