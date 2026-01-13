package com.sapo.mockproject.product.interfaces;

import com.sapo.mockproject.product.application.model.request.ProductVariant.ProductVariantExportRequest;
import com.sapo.mockproject.product.application.model.response.ProductVariantResponse;
import com.sapo.mockproject.product.application.service.ProductVariantService;
import com.sapo.mockproject.shared.domain.entity.BaseResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@RestController
@RequestMapping(value = "/product-variants")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ProductVariantController {
    ProductVariantService productVariantService;

    @GetMapping()
    public ResponseEntity<BaseResponse<PagedModel<ProductVariantResponse>>> getAll(@RequestParam(name = "page", defaultValue = "0") Integer page, @RequestParam(name = "size") Integer size) {
        PagedModel<ProductVariantResponse> productVariantResponseModel = this.productVariantService.getAll(page, size);
        BaseResponse<PagedModel<ProductVariantResponse>> response = BaseResponse.<PagedModel<ProductVariantResponse>>builder()
                .data(productVariantResponseModel)
                .message("Get all product variants success")
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping(value = "/images/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BaseResponse<ProductVariantResponse>> updateProductVariant(@PathVariable Long id, @Valid @RequestPart MultipartFile file) {
        ProductVariantResponse productVariantResponse = this.productVariantService.updateImageForProductVariant(id, file);
        BaseResponse<ProductVariantResponse> response = BaseResponse.<ProductVariantResponse>builder()
                .message("Update product variant success")
                .data(productVariantResponse)
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping(value = "/exports")
    public StreamingResponseBody exportProductToExcel(@Valid @ModelAttribute ProductVariantExportRequest productVariantExportRequest) {
        return this.productVariantService.exportProductVariant(productVariantExportRequest);
    }
}
