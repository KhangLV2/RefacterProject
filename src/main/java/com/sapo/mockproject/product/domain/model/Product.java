package com.sapo.mockproject.product.domain.model;

import com.sapo.mockproject.Utils.StorageUtil;
import com.sapo.mockproject.shared.domain.entity.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.util.StringUtils;


@Entity
@Table(name = "products")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Product extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false)
    private String name;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProductVariant> variants = new ArrayList<>();

    private String imageUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String option1name;
    private String option2name;
    private String option3name;

    @Column(columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean isDeleted;

    public static Product create(Category category,
                                 String name,
                                 String description,
                                 String opt1,
                                 String opt2,
                                 String opt3,
                                 String imageUrl) {
        return Product.builder()
                .category(category)
                .name(name)
                .description(description)
                .option1name(opt1)
                .option2name(opt2)
                .option3name(opt3)
                .imageUrl(imageUrl)
                .isDeleted(false)
                .build();
    }

    public void addVariant(ProductVariant variant) {
        variant.setProduct(this);
        this.variants.add(variant);
    }

    public void addVariants(List<ProductVariant> list) {
        if (list != null) list.forEach(this::addVariant);
    }

    public void updateInfo(String name, String desc, String opt1, String opt2, String opt3) {
        this.name = name;
        this.description = desc;
        this.option1name = opt1;
        this.option2name = opt2;
        this.option3name = opt3;
    }

    public void changeCategory(Category category) {
        this.category = category;
    }

    public void updateImage(String newImageUrl, StorageUtil storageUtil) {
        if (StringUtils.hasText(this.imageUrl)) {
            storageUtil.deleteImage(this.imageUrl);
        }
        this.imageUrl = newImageUrl;
    }

    public void replaceVariants(List<ProductVariant> updatedVariants) {
        for (ProductVariant v : this.variants) {
            boolean exists = updatedVariants.stream().anyMatch(v::equals);
            if (!exists) v.markDeleted();
        }
        // Gán lại danh sách
        this.variants.clear();
        addVariants(updatedVariants);
    }

    public void markDeleted() {
        this.isDeleted = true;
        this.variants.forEach(ProductVariant::markDeleted);
    }

}