package com.sapo.mockproject.product.application.model.request.productVariant;

import com.sapo.mockproject.contant.ExportType;
import com.sapo.mockproject.product.application.model.request.product.ProductSearchRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductVariantExportRequest extends ProductSearchRequest {
    ExportType type = ExportType.XLSX;
    @Max(value = 100000, message = "Export limit cannot exceed 100000")
    @Min(value = 0, message = "Export limit must be greater than or equal to 0")
    Integer exportLimit = 1000;
}
