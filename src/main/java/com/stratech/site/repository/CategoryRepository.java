package com.stratech.site.repository;

import com.stratech.site.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByOrderByPositionAscNameAsc();

    List<Category> findByPublishedTrueOrderByPositionAscNameAsc();

    Optional<Category> findBySlug(String slug);

    boolean existsByParentId(Long parentId);
}
