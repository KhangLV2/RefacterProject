package com.sapo.mockproject.product.domain.model;

import com.sapo.mockproject.shared.domain.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "product_variant")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ProductVariant extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    Product product;
    @Column(nullable = false)
    String sku;
    @Column(nullable = false, precision = 18, scale = 2)
    BigDecimal price;
    @Column(nullable = false)
    Long stock;
    @Column()
    String imageUrl;
    @Column()
    String option1value;
    @Column()
    String option2value;
    @Column()
    String option3value;
    @Column(columnDefinition = "BOOLEAN DEFAULT FALSE")
    boolean isDeleted;

    @Version
    @Column(nullable = false)
    Long version = 0L;

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof ProductVariant other)) {
            return false;
        }
        return this.id.equals(other.id);
    }
}
