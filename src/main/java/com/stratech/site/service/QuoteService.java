package com.stratech.site.service;

import com.stratech.site.domain.Product;
import com.stratech.site.domain.QuoteRequest;
import com.stratech.site.domain.enums.PublicationStatus;
import com.stratech.site.domain.enums.QuoteStatus;
import com.stratech.site.dto.PageResponse;
import com.stratech.site.dto.QuoteCreateRequest;
import com.stratech.site.dto.QuoteCreatedResponse;
import com.stratech.site.dto.QuoteResponse;
import com.stratech.site.dto.QuoteUpdateRequest;
import com.stratech.site.exception.InvalidRequestException;
import com.stratech.site.exception.NotFoundException;
import com.stratech.site.repository.ProductRepository;
import com.stratech.site.repository.QuoteRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class QuoteService {

    private final QuoteRepository quotes;
    private final ProductRepository products;
    private final ApplicationEventPublisher events;

    public QuoteService(QuoteRepository quotes, ProductRepository products, ApplicationEventPublisher events) {
        this.quotes = quotes;
        this.products = products;
        this.events = events;
    }

    @Transactional
    public QuoteCreatedResponse submit(QuoteCreateRequest request) {
        String message = request.message() == null ? "" : request.message().strip();
        if (request.items().isEmpty() && message.isEmpty()) {
            throw new InvalidRequestException("Ajoutez un produit ou décrivez votre besoin.");
        }
        String number = "DEV-%05d".formatted(quotes.nextNumber());
        QuoteRequest quote = new QuoteRequest(number, request.customerName().strip(), request.company(),
                request.email().strip(), request.phone(), request.topic(), message);
        for (QuoteCreateRequest.Item item : request.items()) {
            Product product = products.findById(item.productId())
                    .filter(found -> found.getStatus() == PublicationStatus.PUBLISHED)
                    .orElseThrow(() -> new InvalidRequestException(
                            "Un produit de votre sélection n'est plus proposé. Retirez-le puis renvoyez la demande."));
            quote.addItem(product, item.quantity());
        }
        quotes.save(quote);
        events.publishEvent(new QuoteSubmittedEvent(QuoteResponse.of(quote)));
        return new QuoteCreatedResponse(number);
    }

    public PageResponse<QuoteResponse> search(String term, QuoteStatus status, int page, int size) {
        List<Specification<QuoteRequest>> criteria = new ArrayList<>();
        if (status != null) {
            criteria.add((root, query, builder) -> builder.equal(root.get("status"), status));
        }
        if (term != null && !term.isBlank()) {
            String pattern = "%" + term.strip().toLowerCase(Locale.ROOT) + "%";
            criteria.add((root, query, builder) -> builder.or(
                    builder.like(builder.lower(root.get("number")), pattern),
                    builder.like(builder.lower(root.get("customerName")), pattern),
                    builder.like(builder.lower(root.get("company")), pattern)));
        }
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 60),
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        return PageResponse.of(quotes.findAll(Specification.allOf(criteria), pageable), QuoteResponse::of);
    }

    @Transactional
    public QuoteResponse follow(Long id, QuoteUpdateRequest request) {
        QuoteRequest quote = quotes.findById(id)
                .orElseThrow(() -> new NotFoundException("Cette demande n'existe pas."));
        quote.follow(request.status(), request.internalNote());
        return QuoteResponse.of(quote);
    }
}
