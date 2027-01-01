package com.stratech.site.dto;

import com.stratech.site.domain.enums.QuoteStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record QuoteUpdateRequest(@NotNull QuoteStatus status, @NotNull @Size(max = 4000) String internalNote) {
}
