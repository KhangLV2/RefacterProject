package com.sapo.mockproject.product.application.service;

import com.sapo.mockproject.product.application.model.response.ProductVariantResponse;
import com.sapo.mockproject.Utils.ExportFile.ExportFileInstant;
import com.sapo.mockproject.Utils.ExportFile.FileExportResponseUtil;
import com.sapo.mockproject.Utils.ExportFile.IExportUtil;
import com.sapo.mockproject.Utils.StorageUtil;
import com.sapo.mockproject.product.application.model.request.ProductVariant.ProductVariantExportRequest;
import com.sapo.mockproject.product.domain.model.Product;
import com.sapo.mockproject.product.domain.repository.ProductRepository;
import com.sapo.mockproject.product.domain.repository.ProductVariantRepository;
import com.sapo.mockproject.product.application.model.Transfer.Excel.ProductVariantExcelDto;
import com.sapo.mockproject.product.domain.model.ProductVariant;
import java.time.LocalDate;
import java.util.List;
import com.sapo.mockproject.shared.domain.exception.AppException;
import com.sapo.mockproject.shared.domain.exception.ExceptionVariable;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ProductVariantService {
    ProductVariantMapper productVariantMapper;
    ProductVariantRepository productVariantRepository;
    ProductRepository productRepository;
    StorageUtil storageUtil;
    ExportFileInstant exportFileInstant;
    FileExportResponseUtil fileExportResponseUtil;

    @Transactional(readOnly = true)
    public PagedModel<ProductVariantResponse> getAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductVariant> productVariants = this.productVariantRepository.findAll(pageable);
        return new PagedModel<>(productVariants.map(this.productVariantMapper::toProductvariantResponse));
    }

    @Transactional
    public ProductVariantResponse updateImageForProductVariant(Long id, MultipartFile file) {
        ProductVariant productVariant = this.productVariantRepository.findById(id)
                .orElseThrow(() -> new AppException(ExceptionVariable.PRODUCT_VARIANT_NOT_FOUND));
        String imageUrl = this.storageUtil.uploadFile(file);
        if (StringUtils.hasText(productVariant.getImageUrl())) {
            this.storageUtil.deleteImage(productVariant.getImageUrl());
        }
        productVariant.setImageUrl(imageUrl);
        this.productVariantRepository.save(productVariant);
        return this.productVariantMapper.toProductvariantResponse(productVariant);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateVariantStockOnce(Long variantId, int qty) {
        ProductVariant productVariant = this.productVariantRepository.findById(variantId)
                .orElseThrow(() -> new AppException(ExceptionVariable.PRODUCT_VARIANT_NOT_FOUND));
        productVariant.setStock(productVariant.getStock() - qty);
        this.productVariantRepository.save(productVariant);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateVariantStockOnce(Long variantId, int qty, boolean isReturn) {
        ProductVariant productVariant = this.productVariantRepository.findById(variantId)
                .orElseThrow(() -> new AppException(ExceptionVariable.PRODUCT_VARIANT_NOT_FOUND));
        if (isReturn) {
            productVariant.setStock(productVariant.getStock() + qty);
        } else {
            productVariant.setStock(productVariant.getStock() - qty);
        }
        this.productVariantRepository.save(productVariant);
    }

    @Transactional
    public StreamingResponseBody exportProductVariant(ProductVariantExportRequest productVariantExportRequest) {
        try {
            String type = this.exportFileInstant.getMetadataFile(productVariantExportRequest.getType());
            String fileName = "product_variants_page_" + productVariantExportRequest.getPage() + "_" + System.currentTimeMillis() + "." + productVariantExportRequest.getType().name().toLowerCase();
            LocalDate endDate = productVariantExportRequest.getToCreatedDate() != null ? productVariantExportRequest.getToCreatedDate().toLocalDate() : null;
            LocalDate startDate = productVariantExportRequest.getFromCreatedDate() != null ? productVariantExportRequest.getFromCreatedDate().toLocalDate() : null;
            String query = StringUtils.hasText(productVariantExportRequest.getQuery()) ? productVariantExportRequest.getQuery().strip() : null;
            List<Long> categoryIds = productVariantExportRequest.getCategoryIds();
            Sort sort = Sort.by(productVariantExportRequest.getSortOrder(), "createdDate");
            Pageable pageable = PageRequest.of(productVariantExportRequest.getPage(), productVariantExportRequest.getExportLimit(), sort);
            Page<Product> products = this.productRepository.searchProducts(query, categoryIds, startDate, endDate, pageable);
            List<ProductVariantExcelDto> productVariantExcelDtos = products.getContent().stream()
                    .flatMap(p -> p.getVariants().stream())
                    .filter(variant -> !variant.isDeleted())
                    .map(this.productVariantMapper::toProductVariantExcelDto)
                    .toList();
            IExportUtil exportUtil = this.exportFileInstant.getInstant().get(type);
            exportUtil.createExcel(ProductVariantExcelDto.class, productVariantExcelDtos, fileName);
            return this.fileExportResponseUtil.toStreamingResponseBody(fileName);
        } catch (Exception e) {
            throw new AppException(ExceptionVariable.SERVER_INTERNAL_ERROR);
        }
    }
}
