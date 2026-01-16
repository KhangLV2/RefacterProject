package com.sapo.mockproject.product.domain.model;

import com.sapo.mockproject.utils.StorageUtil;
import com.sapo.mockproject.shared.domain.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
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
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Objects;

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
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private String sku;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Long stock;

    private String imageUrl;
    private String option1value;
    private String option2value;
    private String option3value;

    @Column(columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean isDeleted;

    @Version
    @Column(nullable = false)
    private Long version = 0L;

    public static ProductVariant create(String sku,BigDecimal price,
                       Long stock,String option1value,
                       String option2value,String option3value){
        return ProductVariant.builder()
                .sku(sku)
                .price(price)
                .stock(stock)
                .option1value(option1value)
                .option2value(option2value)
                .option3value(option3value)
                .isDeleted(false)
                .build();
    }

    public void update(String sku, BigDecimal price, Long stock,
                       String opt1, String opt2, String opt3) {
        this.sku = sku;
        this.price = price;
        this.stock = stock;
        this.option1value = opt1;
        this.option2value = opt2;
        this.option3value = opt3;
    }

    public void updateFrom(ProductVariant source) {
        this.sku = source.sku;
        this.price = source.price;
        this.stock = source.stock;
        this.option1value = source.option1value;
        this.option2value = source.option2value;
        this.option3value = source.option3value;
    }

    //xác định 2 ProductVariant có phải là CÙNG MỘT THỰC THỂ không
    public boolean sameIdentity(ProductVariant other) {
        return other != null
                && this.id != null
                && this.id.equals(other.id);
    }

    public void updateImage(String newImageUrl, StorageUtil storageUtil) {
        if (StringUtils.hasText(this.imageUrl)) {
            storageUtil.deleteImage(this.imageUrl);
        }
        this.imageUrl = newImageUrl;
    }

    public void markDeleted() {
        this.isDeleted = true;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof ProductVariant other)) return false;
        return this.id != null && this.id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}