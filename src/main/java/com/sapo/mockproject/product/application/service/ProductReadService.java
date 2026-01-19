package com.sapo.mockproject.product.application.service;

import com.sapo.mockproject.product.application.model.request.product.ProductSearchRequest;
import com.sapo.mockproject.product.application.model.response.ProductResponse;
import com.sapo.mockproject.product.application.model.response.ProductVariantResponse;
import com.sapo.mockproject.product.domain.model.Product;
import com.sapo.mockproject.product.domain.model.ProductVariant;
import com.sapo.mockproject.product.domain.repository.ProductRepository;
import com.sapo.mockproject.product.domain.repository.ProductVariantRepository;
import com.sapo.mockproject.shared.domain.exception.AppException;
import com.sapo.mockproject.shared.domain.exception.ExceptionVariable;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductReadService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductMapper productMapper;
    private final ProductVariantMapper productVariantMapper;

    @Transactional(readOnly = true)
    public PagedModel<ProductResponse> getAllProducts(ProductSearchRequest req) {
        Sort sort = Sort.by(req.getSortOrder(), "createdDate");
        Pageable pageable = PageRequest.of(req.getPage(), req.getLimit(), sort);
        Page<Product> products = productRepository.searchProducts(
                req.getQuery().strip(),
                req.getCategoryIds(),
                req.getFromCreatedDate() != null ? req.getFromCreatedDate() : null,
                req.getToCreatedDate() != null ? req.getToCreatedDate() : null,
                pageable
        );
        return new PagedModel<>(products.map(productMapper::toProductResponse));
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new AppException(ExceptionVariable.PRODUCT_NOT_FOUND));
        return productMapper.toProductResponse(product);
    }

    @Transactional(readOnly = true)
    public PagedModel<ProductVariantResponse> getAllProductVariants(ProductSearchRequest req) {
        Pageable pageable = PageRequest.of(req.getPage(), req.getLimit());
        Page<ProductVariant> variants = productVariantRepository.searchProductsVariant(req.getQuery(), pageable);
        return new PagedModel<>(variants.map(productVariantMapper::toProductvariantResponse));
    }
}

