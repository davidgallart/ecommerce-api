package com.david.ecommerce.application.service;

import com.david.ecommerce.domain.exceptions.InvalidInputException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;
import java.util.TreeSet;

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
        if (!allowedFields.contains(order.getProperty())) {
            throw new InvalidInputException("Invalid sort field '" + order.getProperty()
                + "'. Allowed: " + String.join(", ", new TreeSet<>(allowedFields)));
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
            Sort.by(order.getDirection(), order.getProperty()));
    }
}
