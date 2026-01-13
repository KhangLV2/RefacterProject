package com.sapo.mockproject.product.application.service;

import com.sapo.mockproject.product.application.model.response.ProductVariantResponse;
import com.sapo.mockproject.product.application.model.request.Product.ProductCreateRequest;
import com.sapo.mockproject.product.application.model.request.Product.ProductSearchRequest;
import com.sapo.mockproject.product.application.model.request.Product.ProductUpdateRequest;
import com.sapo.mockproject.product.application.model.response.ProductResponse;
import com.sapo.mockproject.product.domain.model.Category;
import com.sapo.mockproject.product.domain.model.Product;
import com.sapo.mockproject.product.domain.model.ProductVariant;
import com.sapo.mockproject.product.domain.repository.CategoryRepository;
import com.sapo.mockproject.product.domain.repository.ProductRepository;
import com.sapo.mockproject.product.domain.repository.ProductVariantRepository;

import java.time.LocalDate;
import java.util.List;

import com.sapo.mockproject.shared.domain.exception.AppException;
import com.sapo.mockproject.shared.domain.exception.ExceptionVariable;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductService {
    ProductRepository productRepository;
    ProductMapper productMapper;
    ProductVariantMapper productVariantMapper;
    CategoryRepository categoryRepository;
    ProductVariantRepository productVariantRepository;

    @Transactional(readOnly = true)
    public PagedModel<ProductResponse> getAllProducts(ProductSearchRequest productSearchRequest) {
        Sort sort = Sort.by(productSearchRequest.getSortOrder(), "createdDate");
        Pageable pageable = PageRequest.of(productSearchRequest.getPage(), productSearchRequest.getLimit(), sort);
        LocalDate startDate = productSearchRequest.getFromCreatedDate() != null ? productSearchRequest.getFromCreatedDate().toLocalDate() : null;
        LocalDate endDate = productSearchRequest.getToCreatedDate() != null ? productSearchRequest.getToCreatedDate().toLocalDate() : null;
        String query = productSearchRequest.getQuery().strip();
        List<Long> categoryIds = productSearchRequest.getCategoryIds();
        Page<Product> products = this.productRepository.searchProducts(query, categoryIds, startDate, endDate, pageable);
        return new PagedModel<>(products.map(this.productMapper::toProductResponse));
    }

    @Transactional(readOnly = true)
    public PagedModel<ProductVariantResponse> getAllProductsVariant(ProductSearchRequest productSearchRequest) {
        Pageable pageable = PageRequest.of(productSearchRequest.getPage(), productSearchRequest.getLimit());
        Page<ProductVariant> products = this.productVariantRepository.searchProductsVariant(productSearchRequest.getQuery(), pageable);
        return new PagedModel<>(products.map(this.productVariantMapper::toProductvariantResponse));
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductByID(Long id) {
        Product product = this.productRepository.findById(id)
                .orElseThrow(() -> new AppException(ExceptionVariable.PRODUCT_NOT_FOUND));
        return this.productMapper.toProductResponse(product);
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductUpdateRequest productUpdateRequest) {
        Product product = this.getProductEntityByID(id);
        this.productMapper.toProduct(productUpdateRequest, product);
        this.productRepository.save(product);
        return this.productMapper.toProductResponse(product);
    }

    @Transactional
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new AppException(ExceptionVariable.PRODUCT_NOT_FOUND)
                );

        product.setDeleted(true);

        for (ProductVariant variant : product.getVariants()) {
            variant.setDeleted(true);
        }

        productRepository.save(product);
    }


    @Transactional
    public void deleteProductVariant(Long id) {

        ProductVariant productVariant = productVariantRepository.findById(id)
                .orElseThrow(() ->
                        new AppException(ExceptionVariable.PRODUCT_VARIANT_NOT_FOUND)
                );

        productVariant.setDeleted(true);

        productVariantRepository.save(productVariant);
    }


    @Transactional(readOnly = true)
    public Product getProductEntityByID(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new AppException(ExceptionVariable.PRODUCT_NOT_FOUND));
    }

    @Transactional
    public ProductResponse createProduct(ProductCreateRequest productCreateRequest) {
        Product product = this.productMapper.toProduct(productCreateRequest);
        Category category = this.categoryRepository.findById(productCreateRequest.getCategoryId())
                .orElseThrow(() -> new AppException(ExceptionVariable.CATEGORY_NOT_FOUND));
        product.setCategory(category);
        if (!productCreateRequest.getVariants().isEmpty()) {
            List<ProductVariant> variants = productCreateRequest.getVariants()
                    .stream()
                    .map(productVariantCreateDto -> this.productVariantMapper.toVariant(productVariantCreateDto, product))
                    .toList();
            product.setVariants(variants);
        }
        this.productRepository.save(product);
        return this.productMapper.toProductResponse(product);
    }
}
