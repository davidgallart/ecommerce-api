package com.david.ecommerce.application.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

public final class PageableSanitizer {

    private PageableSanitizer() {
    }

    public static Pageable sanitize(Pageable pageable, Set<String> allowedFields,
                                    String defaultField, Sort.Direction defaultDirection) {
        Sort sort = pageable.getSort();
        if (sort.isUnsorted()) {
            return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(defaultDirection, defaultField));
        }
        Sort.Order order = sort.iterator().next();
        String property = allowedFields.contains(order.getProperty()) ? order.getProperty() : defaultField;
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
            Sort.by(order.getDirection(), property));
    }
}
