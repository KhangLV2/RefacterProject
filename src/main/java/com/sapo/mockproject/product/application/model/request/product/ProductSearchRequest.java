package com.sapo.mockproject.product.application.model.request.product;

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
public class ProductSearchRequest {

    Integer page = 0;

    Integer limit = 10;

    String query;

    Sort.Direction sortOrder = Sort.Direction.DESC;

    List<Long> categoryIds;

    LocalDate fromCreatedDate;

    LocalDate toCreatedDate;
}
