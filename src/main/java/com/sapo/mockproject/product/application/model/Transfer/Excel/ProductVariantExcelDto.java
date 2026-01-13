package com.sapo.mockproject.product.application.model.Transfer.Excel;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductVariantExcelDto {
    String productName;
    String sku;
    BigDecimal price;
    Long stock;
    String imageUrl;
    String category;
    String option1name;
    String option2name;
    String option3name;
    String option1value;
    String option2value;
    String option3value;
    String description;
    String thumbnail;
    Instant createdDate;
    String createdBy;

    String productName_NAME = "Tên sản phẩm";
    String sku_NAME = "Mã SKU";
    String price_NAME = "Giá bán";
    String stock_NAME = "Số lượng tồn kho";
    String imageUrl_NAME = "URL hình ảnh";
    String option1value_NAME = "Giá trị tùy chọn 1";
    String option2value_NAME = "Giá trị tùy chọn 2";
    String option3value_NAME = "Giá trị tùy chọn 3";
    String category_NAME = "Danh mục";
    String description_NAME = "Mô tả";
    String option1name_NAME = "Tên tùy chọn 1";
    String option2name_NAME = "Tên tùy chọn 2";
    String option3name_NAME = "Tên tùy chọn 3";
    String thumbnail_NAME = "Hình ảnh đại diện sản phẩm";
    String createdDate_NAME = "Ngày tạo";
    String createdBy_NAME = "Người tạo";
}
