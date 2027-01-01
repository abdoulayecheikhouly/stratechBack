package com.stratech.site.service;

import org.springframework.data.domain.Sort;

public enum ProductSort {
    NAME(Sort.by("name")),
    NEWEST(Sort.by(Sort.Direction.DESC, "createdAt", "id"));

    private final Sort sort;

    ProductSort(Sort sort) {
        this.sort = sort;
    }

    Sort toSort() {
        return sort;
    }
}
