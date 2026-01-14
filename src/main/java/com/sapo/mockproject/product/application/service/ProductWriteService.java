package com.sapo.mockproject.product.application.service;

import com.sapo.mockproject.Utils.StorageUtil;
import com.sapo.mockproject.product.application.model.request.Product.ProductCreateRequest;
import com.sapo.mockproject.product.application.model.request.Product.ProductUpdateRequest;
import com.sapo.mockproject.product.application.model.response.ProductResponse;
import com.sapo.mockproject.product.domain.model.Category;
import com.sapo.mockproject.product.domain.model.Product;
import com.sapo.mockproject.product.domain.model.ProductVariant;
import com.sapo.mockproject.product.domain.repository.CategoryRepository;
import com.sapo.mockproject.product.domain.repository.ProductRepository;
import com.sapo.mockproject.product.domain.repository.ProductVariantRepository;
import com.sapo.mockproject.shared.domain.exception.AppException;
import com.sapo.mockproject.shared.domain.exception.ExceptionVariable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductWriteService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final StorageUtil storageUtil;

    public ProductResponse createProduct(ProductCreateRequest req) {
        Category category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new AppException(ExceptionVariable.CATEGORY_NOT_FOUND));

        String imageUrl = null;
        if (req.getImageUrl() != null && !req.getImageUrl().isEmpty()) {
            imageUrl = storageUtil.uploadFile(req.getImageUrl());
        }


        Product product = Product.create(
                category,
                req.getName(),
                req.getDescription(),
                req.getOption1name(),
                req.getOption2name(),
                req.getOption3name(),
                imageUrl
        );

        if (req.getVariants() != null && !req.getVariants().isEmpty()) {
            List<ProductVariant> variants = req.getVariants().stream()
                    .map(dto -> ProductVariant.builder()
                            .sku(dto.getSku())
                            .price(dto.getPrice())
                            .stock(dto.getStock())
                            .option1value(dto.getOption1value())
                            .option2value(dto.getOption2value())
                            .option3value(dto.getOption3value())
                            .isDeleted(false)
                            .build())
                    .toList();
            product.addVariants(variants);
        }

        productRepository.save(product);
        return productMapper.toProductResponse(product);
    }

    public ProductResponse updateProduct(Long id, ProductUpdateRequest req) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new AppException(ExceptionVariable.PRODUCT_NOT_FOUND));
        Category category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new AppException(ExceptionVariable.CATEGORY_NOT_FOUND));

        product.updateInfo(req.getName(), req.getDescription(),
                req.getOption1name(), req.getOption2name(), req.getOption3name());
        product.changeCategory(category);

        if (req.getImageUrl() != null && !req.getImageUrl().isEmpty()) {
            String newImageUrl = storageUtil.uploadFile(req.getImageUrl());
            product.updateImage(newImageUrl, storageUtil);
        }


        if (req.getVariants() != null) {
            List<ProductVariant> updatedVariants = new ArrayList<>();
            for (var dto : req.getVariants()) {
                ProductVariant variant;
                if (dto.getId() != null) {
                    variant = productVariantRepository.findById(dto.getId())
                            .orElseThrow(() -> new AppException(ExceptionVariable.PRODUCT_VARIANT_NOT_FOUND));
                    variant.update(dto.getSku(), BigDecimal.valueOf(dto.getPrice()),
                            dto.getStock(), dto.getOption1value(),
                            dto.getOption2value(), dto.getOption3value());
                } else {
                    variant = ProductVariant.builder()
                            .sku(dto.getSku())
                            .price(BigDecimal.valueOf(dto.getPrice()))
                            .stock(dto.getStock())
                            .option1value(dto.getOption1value())
                            .option2value(dto.getOption2value())
                            .option3value(dto.getOption3value())
                            .isDeleted(false)
                            .build();
                }
                variant.setProduct(product);
                updatedVariants.add(variant);
            }
            product.replaceVariants(updatedVariants);
        }

        productRepository.save(product);
        return productMapper.toProductResponse(product);
    }

    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new AppException(ExceptionVariable.PRODUCT_NOT_FOUND));
        product.markDeleted();
        productRepository.save(product);
    }

    public void deleteProductVariant(Long id) {
        ProductVariant variant = productVariantRepository.findById(id)
                .orElseThrow(() -> new AppException(ExceptionVariable.PRODUCT_VARIANT_NOT_FOUND));
        variant.markDeleted();
        productVariantRepository.save(variant);
    }
}
