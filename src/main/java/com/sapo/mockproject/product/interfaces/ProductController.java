package com.sapo.mockproject.product.interfaces;

import com.sapo.mockproject.product.application.model.request.Product.ProductCreateRequest;
import com.sapo.mockproject.product.application.model.request.Product.ProductSearchRequest;
import com.sapo.mockproject.product.application.model.request.Product.ProductUpdateRequest;
import com.sapo.mockproject.product.application.model.response.ProductResponse;
import com.sapo.mockproject.product.application.model.response.ProductVariantResponse;
import com.sapo.mockproject.product.application.service.ProductReadService;
import com.sapo.mockproject.product.application.service.ProductWriteService;
import com.sapo.mockproject.shared.domain.entity.BaseResponse;
import jakarta.servlet.http.HttpServletResponse;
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

import java.util.List;

@RestController
@RequestMapping(value = "/products")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductController {
    ProductReadService productReadService;
    ProductWriteService productWriteService;

    @GetMapping()
    List<ProductResponse> getAllProducts(@ModelAttribute ProductSearchRequest productSearchRequest,
                                         HttpServletResponse response){
        PagedModel<ProductResponse> result = this.productReadService.getAllProducts(productSearchRequest);
        response.addHeader("X-Current-Page", String.valueOf(productSearchRequest.getPage()));
        response.addHeader("X-Page-Size", String.valueOf(productSearchRequest.getLimit()));
        return result.getContent();
    }


    @GetMapping("/{id}")
    public ProductResponse findByID(@PathVariable Long id) {
        return this.productReadService.getProductById(id);
    }

    @GetMapping("/variants")
    public List<ProductVariantResponse> getProductVariants(@ModelAttribute ProductSearchRequest productSearchRequest,
                                                           HttpServletResponse response) {

        PagedModel<ProductVariantResponse> paged =
                this.productReadService.getAllProductVariants(productSearchRequest);
        response.addHeader("X-Current-Page", String.valueOf(productSearchRequest.getPage()));
        response.addHeader("X-Page-Size", String.valueOf(productSearchRequest.getLimit()));
        return paged.getContent();
    }


    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductResponse createProduct(@ModelAttribute @Valid ProductCreateRequest productCreateRequest) {
        return this.productWriteService.createProduct(productCreateRequest);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductResponse updateProduct(@PathVariable Long id,
                                         @ModelAttribute @Valid ProductUpdateRequest productUpdateRequest) {
        return this.productWriteService.updateProduct(id, productUpdateRequest);
    }

    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable Long id) {
        this.productWriteService.deleteProduct(id);
    }

    @DeleteMapping("/variants/{id}")
    public void deleteProductVariant(@PathVariable Long id) {
        this.productWriteService.deleteProductVariant(id);
    }
}
