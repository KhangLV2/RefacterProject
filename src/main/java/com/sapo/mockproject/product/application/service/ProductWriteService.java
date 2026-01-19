package com.sapo.mockproject.product.application.service;

import com.sapo.mockproject.utils.StorageUtil;
import com.sapo.mockproject.product.application.model.request.product.ProductCreateRequest;
import com.sapo.mockproject.product.application.model.request.product.ProductUpdateRequest;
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
import org.springframework.web.multipart.MultipartFile;


@Service
@RequiredArgsConstructor
public class ProductWriteService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final StorageUtil storageUtil;

    @Transactional(readOnly = true)
    public ProductResponse createProduct(ProductCreateRequest req) {

        Category category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new AppException(ExceptionVariable.CATEGORY_NOT_FOUND));

        String imageUrl = uploadImageIfPresent(req.getImageUrl());

        Product product = Product.create(
                category,
                req.getName(),
                req.getDescription(),
                req.getOption1name(),
                req.getOption2name(),
                req.getOption3name(),
                imageUrl
        );

        product.generateVariants(req.getVariants());

        productRepository.save(product);
        return productMapper.toProductResponse(product);
    }

    @Transactional(readOnly = true)
    public ProductResponse updateProduct(Long id, ProductUpdateRequest req) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new AppException(ExceptionVariable.PRODUCT_NOT_FOUND));

        Category category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new AppException(ExceptionVariable.CATEGORY_NOT_FOUND));

        product.updateInfo(
                req.getName(),
                req.getDescription(),
                req.getOption1name(),
                req.getOption2name(),
                req.getOption3name()
        );
        product.changeCategory(category);

        String newImageUrl = uploadImageIfPresent(req.getImageUrl());
        if (newImageUrl != null) {
            product.updateImage(newImageUrl, storageUtil);
        }

        product.syncVariants(req.getVariants());

        productRepository.save(product);
        return productMapper.toProductResponse(product);
    }

    @Transactional(readOnly = true)
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new AppException(ExceptionVariable.PRODUCT_NOT_FOUND));
        product.markDeleted();
        productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public void deleteProductVariant(Long id) {
        ProductVariant variant = productVariantRepository.findById(id)
                .orElseThrow(() -> new AppException(ExceptionVariable.PRODUCT_VARIANT_NOT_FOUND));
        variant.markDeleted();
        productVariantRepository.save(variant);
    }

    private String uploadImageIfPresent(MultipartFile imageFile) {
        if (imageFile == null || imageFile.isEmpty()) {
            return null;
        }
        return storageUtil.uploadFile(imageFile);
    }
}
