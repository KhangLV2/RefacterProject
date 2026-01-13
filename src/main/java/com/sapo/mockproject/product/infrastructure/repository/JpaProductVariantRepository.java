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
    @Query(value = """
            SELECT v FROM ProductVariant v
            WHERE v.product.id IN
            (SELECT DISTINCT p.id
                FROM Product p
                JOIN p.variants v
                WHERE ((:query IS NULL OR (LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))))
                OR (:query IS NULL OR (LOWER(v.sku) LIKE LOWER(CONCAT('%', :query, '%')))))
                AND p.isDeleted = FALSE
            ) ORDER BY v.createdDate DESC
            """)
    Page<ProductVariant> searchProductsVariant(@Param(value = "query") String query, Pageable pageable);

    @Override
    Page<ProductVariant> findAll(Pageable pageable);
}
