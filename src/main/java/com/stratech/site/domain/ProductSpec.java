package com.stratech.site.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record ProductSpec(
        @Column(name = "label", nullable = false, length = 80) String label,
        @Column(name = "spec_value", nullable = false, length = 200) String value) {
}
