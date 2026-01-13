package com.sapo.mockproject.product.domain.repository;


import java.util.List;
import java.util.Optional;
import com.sapo.mockproject.product.domain.model.ProductVariant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Domain repository contract for ProductVariant.
 */
public interface ProductVariantRepository {
    Page<ProductVariant> searchProductsVariant(String query, Pageable pageable);

    Page<ProductVariant> findAll(Pageable pageable);

    List<ProductVariant> findAllById(Iterable<Long> ids);

    Optional<ProductVariant> findById(Long id);

    ProductVariant save(ProductVariant productVariant);


}
