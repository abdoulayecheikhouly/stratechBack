package com.stratech.site.web;

import com.stratech.site.domain.enums.Availability;
import com.stratech.site.dto.PageResponse;
import com.stratech.site.dto.ProductDetail;
import com.stratech.site.dto.ProductSummary;
import com.stratech.site.service.ProductService;
import com.stratech.site.service.ProductSort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    PageResponse<ProductSummary> search(@RequestParam(required = false) String q,
                                        @RequestParam(required = false) String category,
                                        @RequestParam(required = false) Availability availability,
                                        @RequestParam(defaultValue = "NAME") ProductSort sort,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "9") int size) {
        return service.searchPublished(q, category, availability, sort, page, size);
    }

    @GetMapping("/{slug}")
    ProductDetail get(@PathVariable String slug) {
        return service.getPublished(slug);
    }
}
