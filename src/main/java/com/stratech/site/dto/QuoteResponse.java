package com.stratech.site.dto;

import com.stratech.site.domain.QuoteRequest;
import com.stratech.site.domain.enums.QuoteStatus;

import java.time.Instant;
import java.util.List;

public record QuoteResponse(Long id, String number, String customerName, String company, String email, String phone,
                            String topic, String message, QuoteStatus status, String internalNote, Instant createdAt,
                            List<Item> items) {

    public record Item(String productName, int quantity) {
    }

    public static QuoteResponse of(QuoteRequest quote) {
        return new QuoteResponse(quote.getId(), quote.getNumber(), quote.getCustomerName(), quote.getCompany(),
                quote.getEmail(), quote.getPhone(), quote.getTopic(), quote.getMessage(), quote.getStatus(),
                quote.getInternalNote(), quote.getCreatedAt(),
                quote.getItems().stream().map(item -> new Item(item.getProductName(), item.getQuantity())).toList());
    }
}
