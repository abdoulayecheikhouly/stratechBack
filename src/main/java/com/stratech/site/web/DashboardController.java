package com.stratech.site.web;

import com.stratech.site.domain.enums.QuoteStatus;
import com.stratech.site.repository.CategoryRepository;
import com.stratech.site.repository.ProductRepository;
import com.stratech.site.repository.QuoteRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
public class DashboardController {

    public record Dashboard(long newQuotes, long quotesInProgress, long products, long categories) {
    }

    private final QuoteRepository quotes;
    private final ProductRepository products;
    private final CategoryRepository categories;

    public DashboardController(QuoteRepository quotes, ProductRepository products, CategoryRepository categories) {
        this.quotes = quotes;
        this.products = products;
        this.categories = categories;
    }

    @GetMapping
    Dashboard get() {
        return new Dashboard(quotes.countByStatus(QuoteStatus.NEW), quotes.countByStatus(QuoteStatus.IN_PROGRESS),
                products.count(), categories.count());
    }
}
