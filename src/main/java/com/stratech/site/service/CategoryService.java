package com.stratech.site.service;

import com.stratech.site.domain.Category;
import com.stratech.site.domain.enums.PublicationStatus;
import com.stratech.site.dto.CategoryRequest;
import com.stratech.site.dto.CategoryResponse;
import com.stratech.site.exception.ConflictException;
import com.stratech.site.exception.InvalidRequestException;
import com.stratech.site.exception.NotFoundException;
import com.stratech.site.repository.CategoryRepository;
import com.stratech.site.repository.ProductRepository;
import com.stratech.site.util.Slugs;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categories;
    private final ProductRepository products;

    public CategoryService(CategoryRepository categories, ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    public List<CategoryResponse> listPublished() {
        return categories.findByPublishedTrueOrderByPositionAscNameAsc().stream()
                .map(category -> CategoryResponse.of(category,
                        products.countByCategoryIdAndStatus(category.getId(), PublicationStatus.PUBLISHED)))
                .toList();
    }

    public List<CategoryResponse> listAll() {
        return categories.findAllByOrderByPositionAscNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        Category category = new Category();
        apply(category, request);
        return toResponse(categories.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = get(id);
        apply(category, request);
        return toResponse(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = get(id);
        if (products.countByCategoryId(id) > 0) {
            throw new ConflictException("Déplacez d'abord les produits de cette catégorie, puis supprimez-la.");
        }
        if (categories.existsByParentId(id)) {
            throw new ConflictException("Cette catégorie contient des sous-catégories.");
        }
        categories.delete(category);
    }

    public Category get(Long id) {
        return categories.findById(id).orElseThrow(() -> new NotFoundException("Cette catégorie n'existe pas."));
    }

    private void apply(Category category, CategoryRequest request) {
        String slug = Slugs.choose(request.slug(), category.getSlug(), request.name());
        categories.findBySlug(slug)
                .filter(other -> !Objects.equals(other.getId(), category.getId()))
                .ifPresent(other -> {
                    throw new ConflictException("Une autre catégorie utilise déjà cette adresse.");
                });
        Category parent = request.parentId() == null ? null : get(request.parentId());
        rejectCycle(category, parent);
        category.update(request.name().strip(), slug, request.description(), parent,
                request.position(), request.published());
    }

    private static void rejectCycle(Category category, Category parent) {
        for (Category current = parent; current != null; current = current.getParent()) {
            if (category.getId() != null && category.getId().equals(current.getId())) {
                throw new InvalidRequestException("Une catégorie ne peut pas être placée dans elle-même.");
            }
        }
    }

    private CategoryResponse toResponse(Category category) {
        return CategoryResponse.of(category, products.countByCategoryId(category.getId()));
    }
}
