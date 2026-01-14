package com.sapo.mockproject.product.interfaces;

import com.sapo.mockproject.product.application.model.request.Product.ProductCreateRequest;
import com.sapo.mockproject.product.application.model.request.Product.ProductSearchRequest;
import com.sapo.mockproject.product.application.model.request.Product.ProductUpdateRequest;
import com.sapo.mockproject.product.application.model.response.ProductResponse;
import com.sapo.mockproject.product.application.model.response.ProductVariantResponse;
import com.sapo.mockproject.product.application.service.ProductReadService;
import com.sapo.mockproject.product.application.service.ProductWriteService;
import com.sapo.mockproject.shared.domain.entity.BaseResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/products")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductController {
    ProductReadService productReadService;
    ProductWriteService productWriteService;

    @GetMapping()
    public ResponseEntity<BaseResponse<PagedModel<ProductResponse>>> getAllProducts(@ModelAttribute ProductSearchRequest productSearchRequest) {
        PagedModel<ProductResponse> productResponsePagedModel = this.productReadService.getAllProducts(productSearchRequest);
        BaseResponse<PagedModel<ProductResponse>> response = BaseResponse.<PagedModel<ProductResponse>>builder()
                .data(productResponsePagedModel)
                .message("Get all products successfully")
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<BaseResponse<ProductResponse>> findByID(@PathVariable Long id) {
        ProductResponse productResponse = this.productReadService.getProductById(id);
        BaseResponse<ProductResponse> response = BaseResponse.<ProductResponse>builder()
                .data(productResponse)
                .message("OK")
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping(value = "/variants")
    public ResponseEntity<BaseResponse<PagedModel<ProductVariantResponse>>> getProductVariant(@ModelAttribute ProductSearchRequest productSearchRequest) {
        PagedModel<ProductVariantResponse> productResponsePagedModel = this.productReadService.getAllProductVariants(productSearchRequest);
        BaseResponse<PagedModel<ProductVariantResponse>> response = BaseResponse.<PagedModel<ProductVariantResponse>>builder()
                .data(productResponsePagedModel)
                .message("Get all product variants successfully")
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BaseResponse<ProductResponse>> createProduct(@ModelAttribute @Valid ProductCreateRequest productCreateRequest) {
        ProductResponse productResponse = this.productWriteService.createProduct(productCreateRequest);
        BaseResponse<ProductResponse> response = BaseResponse.<ProductResponse>builder()
                .message("Create product successfully")
                .data(productResponse)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BaseResponse<ProductResponse>> updateProduct(@PathVariable Long id, @ModelAttribute @Valid ProductUpdateRequest productUpdateRequest) {
        ProductResponse productResponse = this.productWriteService.updateProduct(id, productUpdateRequest);
        BaseResponse<ProductResponse> response = BaseResponse.<ProductResponse>builder()
                .data(productResponse)
                .message("Product updated successfully")
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping(value = "/{ids}")
    public ResponseEntity<BaseResponse<Void>> delete(@PathVariable Long ids) {
        this.productWriteService.deleteProduct(ids);
        BaseResponse<Void> response = BaseResponse.<Void>builder()
                .message("Product deleted successfully")
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping(value = "/variants/{ids}")
    public ResponseEntity<BaseResponse<Void>> deleteProductVariant(@PathVariable Long ids) {
        this.productWriteService.deleteProductVariant(ids);
        BaseResponse<Void> response = BaseResponse.<Void>builder()
                .message("Product variant deleted successfully")
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
