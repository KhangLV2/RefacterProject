package com.sapo.mockproject.product.application.model.request.Product;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Sort;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductSearchRequest {
    @Builder.Default
    Integer page = 0;
    @Builder.Default
    Integer limit = 10;
    String query;
    @Builder.Default
    Sort.Direction sortOrder = Sort.Direction.DESC;
    List<Long> categoryIds;
    LocalDate fromCreatedDate;
    LocalDate toCreatedDate;
}
