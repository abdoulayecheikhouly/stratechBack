package com.stratech.site.service;

import com.stratech.site.domain.Product;
import com.stratech.site.domain.enums.Availability;
import com.stratech.site.domain.enums.PublicationStatus;
import com.stratech.site.dto.PageResponse;
import com.stratech.site.dto.ProductDetail;
import com.stratech.site.dto.ProductRequest;
import com.stratech.site.dto.ProductSummary;
import com.stratech.site.dto.SpecDto;
import com.stratech.site.exception.ConflictException;
import com.stratech.site.exception.NotFoundException;
import com.stratech.site.repository.ProductRepository;
import com.stratech.site.repository.ProductSpecifications;
import com.stratech.site.util.Slugs;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private static final int MAX_PAGE_SIZE = 60;

    private final ProductRepository products;
    private final CategoryService categories;
    private final SettingsService settings;

    public ProductService(ProductRepository products, CategoryService categories, SettingsService settings) {
        this.products = products;
        this.categories = categories;
        this.settings = settings;
    }

    public PageResponse<ProductSummary> searchPublished(String term, String category, Availability availability,
                                                        ProductSort sort, int page, int size) {
        Specification<Product> criteria = ProductSpecifications
                .matching(term, category, availability, PublicationStatus.PUBLISHED)
                .and(ProductSpecifications.inPublishedCategory());
        boolean showPrices = settings.current().isShowPrices();
        return PageResponse.of(products.findAll(criteria, pageable(page, size, sort.toSort())),
                product -> ProductSummary.of(product, showPrices));
    }

    public ProductDetail getPublished(String slug) {
        Product product = products.findBySlugAndStatusAndCategoryPublishedTrue(slug, PublicationStatus.PUBLISHED)
                .orElseThrow(ProductService::notFound);
        boolean showPrices = settings.current().isShowPrices();
        List<ProductSummary> related = products
                .findTop4ByCategoryIdAndStatusAndIdNotOrderByName(product.getCategory().getId(),
                        PublicationStatus.PUBLISHED, product.getId())
                .stream().map(other -> ProductSummary.of(other, showPrices)).toList();
        return ProductDetail.of(product, showPrices, related);
    }

    public PageResponse<ProductSummary> searchAll(String term, String category, PublicationStatus status,
                                                  int page, int size) {
        return PageResponse.of(products.findAll(ProductSpecifications.matching(term, category, null, status),
                pageable(page, size, Sort.by("name"))), product -> ProductSummary.of(product, true));
    }

    public ProductDetail get(Long id) {
        return ProductDetail.of(find(id), true, List.of());
    }

    @Transactional
    public ProductDetail create(ProductRequest request) {
        Product product = new Product();
        apply(product, request);
        return ProductDetail.of(products.save(product), true, List.of());
    }

    @Transactional
    public ProductDetail update(Long id, ProductRequest request) {
        Product product = find(id);
        apply(product, request);
        return ProductDetail.of(product, true, List.of());
    }

    @Transactional
    public void delete(Long id) {
        products.delete(find(id));
    }

    private void apply(Product product, ProductRequest request) {
        String slug = Slugs.choose(request.slug(), product.getSlug(), request.name());
        products.findBySlug(slug)
                .filter(other -> !Objects.equals(other.getId(), product.getId()))
                .ifPresent(other -> {
                    throw new ConflictException("Un autre produit utilise déjà cette adresse.");
                });
        product.describe(request.name().strip(), slug, request.reference(), request.description().strip(),
                categories.get(request.categoryId()), request.icon());
        product.publish(request.status(), request.availability(), request.price());
        product.replaceDetails(request.images(), request.specs().stream().map(SpecDto::toDomain).toList());
    }

    private Product find(Long id) {
        return products.findById(id).orElseThrow(ProductService::notFound);
    }

    private static PageRequest pageable(int page, int size, Sort sort) {
        return PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_PAGE_SIZE), sort);
    }

    private static NotFoundException notFound() {
        return new NotFoundException("Ce produit n'existe pas ou n'est plus proposé.");
    }
}
