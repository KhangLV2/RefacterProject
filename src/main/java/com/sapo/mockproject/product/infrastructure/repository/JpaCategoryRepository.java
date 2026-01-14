package com.sapo.mockproject.product.infrastructure.repository;

import com.sapo.mockproject.product.domain.model.Category;
import com.sapo.mockproject.product.domain.repository.CategoryRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaCategoryRepository extends JpaRepository<Category,Long>, CategoryRepository {

}
