package com.stratech.site.service;

import com.stratech.site.dto.QuoteResponse;

public record QuoteSubmittedEvent(QuoteResponse quote) {
}
