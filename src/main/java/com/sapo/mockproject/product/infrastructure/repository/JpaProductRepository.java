package com.sapo.mockproject.product.infrastructure.repository;

import com.nimbusds.jose.util.Pair;
import com.sapo.mockproject.product.domain.model.Product;
import com.sapo.mockproject.product.domain.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface JpaProductRepository extends JpaRepository<Product, Long>, ProductRepository {

    @Override
    @Query("""
            SELECT p FROM Product p
            WHERE p.id IN
            (SELECT DISTINCT p.id
                FROM Product p
                JOIN p.variants v
                WHERE ((:keyword IS NULL OR (LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))))
                OR (:keyword IS NULL OR (LOWER(p.category.name) LIKE LOWER(CONCAT('%', :keyword, '%')))))
            )
            AND p.isDeleted = FALSE
            AND (:categoryIds IS NULL OR p.category.id IN (:categoryIds))
            AND (:fromCreatedDate IS NULL OR CAST(p.createdDate as localdate) >= :fromCreatedDate)
            AND (:toCreatedDate IS NULL OR CAST(p.createdDate as localdate) <= :toCreatedDate)
            """)
    Page<Product> searchProducts(@Param("keyword") String keyword,
                                 @Param("categoryIds") List<Long> categoryIds,
                                 @Param("fromCreatedDate") LocalDate fromCreatedDate,
                                 @Param("toCreatedDate") LocalDate toCreatedDate,
                                 Pageable pageable);

    @Override
    @Query(value = """
            SELECT DATE_FORMAT(DATE(p.created_date), '%m-%Y'), SUM(pv.stock)
            FROM products p
            INNER JOIN product_variant pv ON p.id = pv.product_id
            GROUP BY DATE_FORMAT(DATE(p.created_date), '%m-%Y')
            ORDER BY DATE_FORMAT(DATE(p.created_date), '%m-%Y') LIMIT 12
            """, nativeQuery = true)
    List<Pair<String, BigDecimal>> statisticsOverTime();
}

