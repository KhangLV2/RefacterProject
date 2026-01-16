package com.sapo.mockproject.product.infrastructure.repository;

import com.sapo.mockproject.product.domain.model.ProductVariant;
import com.sapo.mockproject.product.domain.repository.ProductVariantRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaProductVariantRepository extends JpaRepository<ProductVariant, Long>, ProductVariantRepository {
    @Override
    @Query("""
    SELECT DISTINCT v
    FROM ProductVariant v
    JOIN v.product p
    WHERE p.isDeleted = FALSE
      AND (
           :query IS NULL
           OR LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))
           OR LOWER(v.sku)  LIKE LOWER(CONCAT('%', :query, '%'))
      )
    ORDER BY v.createdDate DESC
    """)
    Page<ProductVariant> searchProductsVariant(
            @Param("query") String query,
            Pageable pageable
    );

}

