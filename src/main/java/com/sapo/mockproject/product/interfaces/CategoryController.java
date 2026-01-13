package com.sapo.mockproject.product.interfaces;

import com.sapo.mockproject.product.application.model.request.Category.CategoryCreateRequest;
import com.sapo.mockproject.product.application.model.request.Category.CategoryUpdateRequest;
import com.sapo.mockproject.product.application.model.response.CategoryResponse;
import com.sapo.mockproject.product.application.service.CategoryService;
import com.sapo.mockproject.shared.domain.entity.BaseResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/categories")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CategoryController {
    CategoryService categoryService;

    @GetMapping()
    public ResponseEntity<BaseResponse<PagedModel<CategoryResponse>>> pagination(
            @RequestParam(name = "page", defaultValue = "0") Integer page,
            @RequestParam(name = "limit", defaultValue = "10") Integer limit
    ) {
        PagedModel<CategoryResponse> categoryResponsePagedModel = this.categoryService.getAllCategories(page, limit);
        BaseResponse<PagedModel<CategoryResponse>> response = BaseResponse.<PagedModel<CategoryResponse>>builder()
                .message("Category get all success")
                .data(categoryResponsePagedModel)
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping()
    public ResponseEntity<BaseResponse<CategoryResponse>> createCategory(@RequestBody @Valid CategoryCreateRequest categoryCreateRequest) {
        CategoryResponse categoryResponse = this.categoryService.createCategory(categoryCreateRequest);
        BaseResponse<CategoryResponse> response = BaseResponse.<CategoryResponse>builder()
                .message("Add category success")
                .data(categoryResponse)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping(value = "/{id}")
    public ResponseEntity<BaseResponse<?>> updateCategory(@PathVariable Long id, @RequestBody @Valid CategoryUpdateRequest categoryUpdateRequest) {
        CategoryResponse categoryResponse = this.categoryService.updateCategory(id, categoryUpdateRequest);
        BaseResponse<CategoryResponse> response = BaseResponse.<CategoryResponse>builder()
                .message("Update category success")
                .data(categoryResponse)
                .build();
        return ResponseEntity.ok(response);
    }
}
