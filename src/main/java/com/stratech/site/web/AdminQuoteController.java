package com.stratech.site.web;

import com.stratech.site.domain.enums.QuoteStatus;
import com.stratech.site.dto.PageResponse;
import com.stratech.site.dto.QuoteResponse;
import com.stratech.site.dto.QuoteUpdateRequest;
import com.stratech.site.service.QuoteService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/quotes")
public class AdminQuoteController {

    private final QuoteService service;

    public AdminQuoteController(QuoteService service) {
        this.service = service;
    }

    @GetMapping
    PageResponse<QuoteResponse> search(@RequestParam(required = false) String q,
                                       @RequestParam(required = false) QuoteStatus status,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "10") int size) {
        return service.search(q, status, page, size);
    }

    @PutMapping("/{id}")
    QuoteResponse follow(@PathVariable Long id, @Valid @RequestBody QuoteUpdateRequest request) {
        return service.follow(id, request);
    }
}
