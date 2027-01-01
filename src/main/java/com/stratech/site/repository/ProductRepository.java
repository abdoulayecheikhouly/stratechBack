package com.stratech.site.repository;

import com.stratech.site.domain.Product;
import com.stratech.site.domain.enums.PublicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    Optional<Product> findBySlug(String slug);

    Optional<Product> findBySlugAndStatusAndCategoryPublishedTrue(String slug, PublicationStatus status);

    List<Product> findTop4ByCategoryIdAndStatusAndIdNotOrderByName(Long categoryId, PublicationStatus status, Long id);

    long countByCategoryId(Long categoryId);

    long countByCategoryIdAndStatus(Long categoryId, PublicationStatus status);
}
